package edu.whu.minispring.internal;

import edu.whu.minispring.ScopeType;
import edu.whu.minispring.exception.BeanRegistrationException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BeanDefinitionRegistry {
    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    public void register(String name, Class<?> beanClass, ScopeType scope) {
        if (definitions.containsKey(name)) {
            throw new BeanRegistrationException("duplicate bean: " + name);
        }
        definitions.put(name, new BeanDefinition(name, beanClass, scope));
    }

    public BeanDefinition find(String name) {
        return definitions.get(name);
    }

    public List<BeanDefinition> findByType(Class<?> requiredType) {
        List<BeanDefinition> found = new ArrayList<>();
        for (BeanDefinition definition : definitions.values()) {
            if (requiredType.isAssignableFrom(definition.beanClass())) {
                found.add(definition);
            }
        }
        return found;
    }
}
