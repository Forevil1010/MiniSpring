package edu.whu.minispring.internal;

import edu.whu.minispring.ScopeType;
import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.exception.AmbiguousBeanException;
import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import edu.whu.minispring.exception.ContainerClosedException;
import edu.whu.minispring.exception.ContainerStateException;
import edu.whu.minispring.exception.NoSuchBeanException;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class DefaultBeanFactory implements BeanFactory {
    private final BeanDefinitionRegistry registry;
    private final ContainerRuntime runtime;
    private final SingletonScope singletonScope = new SingletonScope();
    private final PrototypeScope prototypeScope = new PrototypeScope();
    private final ProxyFactory proxyFactory;
    private final Deque<String> creating = new ArrayDeque<>();

    public DefaultBeanFactory(BeanDefinitionRegistry registry, ContainerRuntime runtime) {
        this.registry = registry;
        this.runtime = runtime;
        this.proxyFactory = new ProxyFactory(runtime.trace());
    }

    @Override
    public Object getBean(String name) {
        assertRunning();
        BeanDefinition definition = requireDefinition(name);
        Scope scope = definition.scope() == ScopeType.SINGLETON ? singletonScope : prototypeScope;
        return scope.get(name, () -> createGuarded(definition));
    }

    @Override
    public <T> T getBean(Class<T> requiredType) {
        assertRunning();
        List<BeanDefinition> found = registry.findByType(requiredType);
        if (found.isEmpty()) {
            throw new NoSuchBeanException("no bean of type " + requiredType.getName());
        }
        if (found.size() > 1) {
            throw new AmbiguousBeanException("ambiguous beans of type " + requiredType.getName());
        }
        Object bean = getBean(found.get(0).name());
        if (!requiredType.isInstance(bean)) {
            throw new BeanTypeMismatchException(
                    "bean " + found.get(0).name() + " is exposed as " + bean.getClass().getName()
                            + " and is not a " + requiredType.getName());
        }
        return requiredType.cast(bean);
    }

    public List<Throwable> destroySingletons() {
        List<Throwable> errors = new ArrayList<>();
        List<String> order = runtime.initOrder();
        for (int i = order.size() - 1; i >= 0; i--) {
            String name = order.get(i);
            Object target = runtime.destroyTarget(name);
            try {
                invokeAnnotated(target, Destroy.class, name);
            } catch (Throwable ex) {
                errors.add(ex);
            }
        }
        singletonScope.clear();
        return errors;
    }

    private Object createGuarded(BeanDefinition definition) {
        String name = definition.name();
        if (creating.contains(name)) {
            throw new BeanCreationException(cycleMessage(name));
        }
        creating.addLast(name);
        try {
            Created created = build(definition);
            if (definition.scope() == ScopeType.SINGLETON) {
                runtime.rememberSingleton(name, created.target());
            }
            return created.exposed();
        } finally {
            creating.removeLast();
        }
    }

    private Created build(BeanDefinition definition) {
        Class<?> beanClass = definition.beanClass();
        proxyFactory.checkCanProxy(beanClass);
        lifecycleMethod(beanClass, Init.class, definition.name());
        lifecycleMethod(beanClass, Destroy.class, definition.name());
        Constructor<?> constructor = solePublicConstructor(definition.name(), beanClass);
        Object[] arguments = resolveArguments(constructor, definition.name());
        Object target = instantiate(constructor, arguments, definition.name());
        invokeAnnotated(target, Init.class, definition.name());
        Object exposed = proxyFactory.enhance(target, beanClass);
        return new Created(exposed, target);
    }

    private Constructor<?> solePublicConstructor(String beanName, Class<?> beanClass) {
        Constructor<?>[] constructors = beanClass.getConstructors();
        if (constructors.length != 1) {
            throw new BeanCreationException(beanName + " must have exactly one public constructor");
        }
        return constructors[0];
    }

    private Object[] resolveArguments(Constructor<?> constructor, String beanName) {
        Parameter[] parameters = constructor.getParameters();
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            arguments[i] = resolveParameter(parameters[i], beanName);
        }
        return arguments;
    }

    private Object resolveParameter(Parameter parameter, String dependentName) {
        Class<?> type = parameter.getType();
        if (type.isPrimitive()) {
            throw new BeanCreationException(dependentName + " does not support value parameter " + type.getName());
        }
        Qualifier qualifier = parameter.getAnnotation(Qualifier.class);
        if (qualifier != null) {
            BeanDefinition named = registry.find(qualifier.value());
            if (named == null) {
                throw new NoSuchBeanException("no bean named " + qualifier.value());
            }
            if (!type.isAssignableFrom(named.beanClass())) {
                throw new BeanTypeMismatchException(
                        "qualifier " + qualifier.value() + " points at " + named.beanClass().getName()
                                + " which is not assignable to " + type.getName());
            }
            return getBean(named.name());
        }
        List<BeanDefinition> found = registry.findByType(type);
        if (found.isEmpty()) {
            throw new NoSuchBeanException("no bean of type " + type.getName() + " for " + dependentName);
        }
        if (found.size() > 1) {
            throw new AmbiguousBeanException("ambiguous beans of type " + type.getName() + " for " + dependentName);
        }
        return getBean(found.get(0).name());
    }

    private Object instantiate(Constructor<?> constructor, Object[] arguments, String beanName) {
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException ex) {
            throw new BeanCreationException("failed to create " + beanName, ex.getCause());
        } catch (ReflectiveOperationException ex) {
            throw new BeanCreationException("failed to create " + beanName, ex);
        }
    }

    private void invokeAnnotated(Object target, Class<? extends java.lang.annotation.Annotation> annotation, String beanName) {
        Method callback = lifecycleMethod(target.getClass(), annotation, beanName);
        if (callback == null) {
            return;
        }
        try {
            callback.invoke(target);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause() == null ? ex : ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new BeanCreationException(annotation.getSimpleName() + " failed for " + beanName, cause);
        } catch (ReflectiveOperationException ex) {
            throw new BeanCreationException(annotation.getSimpleName() + " failed for " + beanName, ex);
        }
    }

    private Method lifecycleMethod(Class<?> beanClass, Class<? extends java.lang.annotation.Annotation> annotation, String beanName) {
        Method found = null;
        for (Method method : beanClass.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(annotation)) {
                continue;
            }
            if (found != null) {
                throw new BeanCreationException(beanName + " has more than one @" + annotation.getSimpleName());
            }
            if (!Modifier.isPublic(method.getModifiers()) || method.getParameterCount() != 0 || method.getReturnType() != void.class) {
                throw new BeanCreationException(beanName + " @" + annotation.getSimpleName() + " must be a public no-arg void method");
            }
            found = method;
        }
        return found;
    }

    private BeanDefinition requireDefinition(String name) {
        BeanDefinition definition = registry.find(name);
        if (definition == null) {
            throw new NoSuchBeanException("no bean named " + name);
        }
        return definition;
    }

    private void assertRunning() {
        if (runtime.phase() == ContainerRuntime.Phase.NEW) {
            throw new ContainerStateException("getBean is only allowed after start");
        }
        if (runtime.phase() == ContainerRuntime.Phase.CLOSED) {
            throw new ContainerClosedException("getBean is rejected after close");
        }
    }

    private String cycleMessage(String repeatedName) {
        List<String> path = new ArrayList<>();
        boolean started = false;
        for (String name : creating) {
            if (!started && name.equals(repeatedName)) {
                started = true;
            }
            if (started) {
                path.add(name);
            }
        }
        path.add(repeatedName);
        return "cycle[" + String.join(" -> ", path) + "]";
    }

    private record Created(Object exposed, Object target) {
    }
}
