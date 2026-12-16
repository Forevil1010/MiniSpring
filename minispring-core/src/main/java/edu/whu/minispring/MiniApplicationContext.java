package edu.whu.minispring;

import edu.whu.minispring.exception.BeanRegistrationException;
import edu.whu.minispring.exception.ContainerStateException;
import edu.whu.minispring.exception.MiniSpringException;
import edu.whu.minispring.internal.BeanDefinitionRegistry;
import edu.whu.minispring.internal.ContainerRuntime;
import edu.whu.minispring.internal.DefaultBeanFactory;
import edu.whu.minispring.internal.MetricsBeanFactory;

import java.lang.reflect.Modifier;
import java.util.List;

public final class MiniApplicationContext implements AutoCloseable {
    private final ContainerRuntime runtime = new ContainerRuntime();
    private final BeanDefinitionRegistry registry = new BeanDefinitionRegistry();
    private final DefaultBeanFactory beans = new DefaultBeanFactory(registry, runtime);
    private final MetricsBeanFactory metrics = new MetricsBeanFactory(beans);

    public void register(String beanName, Class<?> beanClass, ScopeType scope) {
        if (runtime.phase() != ContainerRuntime.Phase.NEW) {
            throw new BeanRegistrationException("register is only allowed before start");
        }
        if (beanName == null || beanName.isBlank()) {
            throw new BeanRegistrationException("bean name is blank");
        }
        if (beanClass == null) {
            throw new BeanRegistrationException("bean class is null");
        }
        if (scope == null) {
            throw new BeanRegistrationException("scope is null");
        }
        if (!isConcreteClass(beanClass)) {
            throw new BeanRegistrationException(beanClass.getName() + " is not a concrete class");
        }
        registry.register(beanName, beanClass, scope);
    }

    public void start() {
        if (runtime.phase() != ContainerRuntime.Phase.NEW) {
            throw new ContainerStateException("start is only allowed once, before the container is running");
        }
        runtime.start();
    }

    public Object getBean(String beanName) {
        return metrics.getBean(beanName);
    }

    public <T> T getBean(Class<T> requiredType) {
        return metrics.getBean(requiredType);
    }

    public BeanAccessStats getBeanAccessStats() {
        return metrics.stats();
    }

    public List<String> lastMonitorTrace() {
        return runtime.trace().last();
    }

    @Override
    public void close() {
        if (runtime.phase() == ContainerRuntime.Phase.CLOSED) {
            return;
        }
        runtime.close();
        List<Throwable> errors = beans.destroySingletons();
        if (!errors.isEmpty()) {
            MiniSpringException failure = new MiniSpringException("singleton destroy failed");
            errors.forEach(failure::addSuppressed);
            throw failure;
        }
    }

    private boolean isConcreteClass(Class<?> beanClass) {
        int modifiers = beanClass.getModifiers();
        return !beanClass.isInterface()
                && !beanClass.isPrimitive()
                && !beanClass.isArray()
                && !beanClass.isAnnotation()
                && !Modifier.isAbstract(modifiers);
    }
}
