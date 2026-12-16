package edu.whu.minispring.internal;

import java.util.function.Supplier;

public interface Scope {
    Object get(String name, Supplier<Object> creator);
}
