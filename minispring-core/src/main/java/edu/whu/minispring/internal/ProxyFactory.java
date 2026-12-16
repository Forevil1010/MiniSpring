package edu.whu.minispring.internal;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.exception.AopConfigurationException;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

public final class ProxyFactory {
    private final MonitorTrace trace;

    public ProxyFactory(MonitorTrace trace) {
        this.trace = trace;
    }

    public void checkCanProxy(Class<?> beanClass) {
        if (hasMonitoredMethod(beanClass) && beanClass.getInterfaces().length == 0) {
            throw new AopConfigurationException(beanClass.getName() + " has @Monitored but does not implement an interface");
        }
    }

    public Object enhance(Object target, Class<?> beanClass) {
        if (!hasMonitoredMethod(beanClass)) {
            return target;
        }
        Class<?>[] interfaces = beanClass.getInterfaces();
        if (interfaces.length == 0) {
            throw new AopConfigurationException(beanClass.getName() + " has @Monitored but does not implement an interface");
        }
        return Proxy.newProxyInstance(beanClass.getClassLoader(), interfaces, new MonitoredHandler(target, beanClass, trace));
    }

    private boolean hasMonitoredMethod(Class<?> beanClass) {
        for (Method method : beanClass.getMethods()) {
            if (method.getDeclaringClass() == Object.class) {
                continue;
            }
            if (method.isAnnotationPresent(Monitored.class)) {
                return true;
            }
        }
        return false;
    }

    private static final class MonitoredHandler implements InvocationHandler {
        private final Object target;
        private final Class<?> beanClass;
        private final MonitorTrace trace;

        private MonitoredHandler(Object target, Class<?> beanClass, MonitorTrace trace) {
            this.target = target;
            this.beanClass = beanClass;
            this.trace = trace;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                return invokeObjectMethod(proxy, method, args);
            }
            Method implementation = beanClass.getMethod(method.getName(), method.getParameterTypes());
            if (!implementation.isAnnotationPresent(Monitored.class)) {
                return invokeTarget(implementation, args);
            }
            trace.begin();
            try {
                MethodInvocation invocation = new MethodInvocation(
                        List.of(new LoggingInterceptor(), new TimingInterceptor()),
                        implementation,
                        target,
                        args,
                        trace);
                return invocation.proceed();
            } finally {
                trace.end();
            }
        }

        private Object invokeObjectMethod(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == args[0];
                case "toString" -> "MiniSpringProxy[" + beanClass.getName() + "]";
                default -> null;
            };
        }

        private Object invokeTarget(Method implementation, Object[] args) throws Throwable {
            try {
                return implementation.invoke(target, args == null ? new Object[0] : args);
            } catch (InvocationTargetException ex) {
                Throwable cause = ex.getCause();
                if (cause instanceof RuntimeException runtime) {
                    throw runtime;
                }
                if (cause instanceof Error error) {
                    throw error;
                }
                throw new IllegalStateException(cause);
            }
        }
    }
}
