package edu.whu.minispring.internal;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class SingletonScope implements Scope {
    private final Map<String, Object> cache = new HashMap<>();

    @Override
    public Object get(String name, Supplier<Object> creator) {
        Object cached = cache.get(name);
        if (cached != null) {
            return cached;
        }
        Object created = creator.get();
        cache.put(name, created);
        return created;
    }

    public void clear() {
        cache.clear();
    }
}
