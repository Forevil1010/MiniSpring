package edu.whu.minispring.internal;

import edu.whu.minispring.ScopeType;

public record BeanDefinition(String name, Class<?> beanClass, ScopeType scope) {
}
