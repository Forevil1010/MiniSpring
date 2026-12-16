package edu.whu.minispring.internal;

public interface BeanFactory {
    Object getBean(String name);

    <T> T getBean(Class<T> requiredType);
}
