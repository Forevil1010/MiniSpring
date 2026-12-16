package edu.whu.minispring.internal;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public final class MethodInvocation {
    private final List<MethodInterceptor> chain;
    private final Method method;
    private final Object target;
    private final Object[] arguments;
    private final MonitorTrace trace;
    private int index;

    public MethodInvocation(List<MethodInterceptor> chain, Method method, Object target, Object[] arguments, MonitorTrace trace) {
        this.chain = chain;
        this.method = method;
        this.target = target;
        this.arguments = arguments == null ? new Object[0] : arguments;
        this.trace = trace;
    }

    MonitorTrace trace() {
        return trace;
    }

    public Object proceed() throws Throwable {
        if (index < chain.size()) {
            MethodInterceptor interceptor = chain.get(index++);
            return interceptor.invoke(this);
        }
        trace.mark("target");
        try {
            return method.invoke(target, arguments);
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
