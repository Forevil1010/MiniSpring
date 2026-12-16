package edu.whu.minispring.internal;

import java.util.function.Supplier;

public final class PrototypeScope implements Scope {
    @Override
    public Object get(String name, Supplier<Object> creator) {
        return creator.get();
    }
}
