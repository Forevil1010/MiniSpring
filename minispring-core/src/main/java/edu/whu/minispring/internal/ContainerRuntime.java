package edu.whu.minispring.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ContainerRuntime {
    public enum Phase {
        NEW,
        RUNNING,
        CLOSED
    }

    private Phase phase = Phase.NEW;
    private final MonitorTrace trace = new MonitorTrace();
    private final List<String> initOrder = new ArrayList<>();
    private final Map<String, Object> destroyTargets = new LinkedHashMap<>();

    public Phase phase() {
        return phase;
    }

    public void start() {
        phase = Phase.RUNNING;
    }

    public void close() {
        phase = Phase.CLOSED;
    }

    public MonitorTrace trace() {
        return trace;
    }

    void rememberSingleton(String name, Object target) {
        initOrder.add(name);
        destroyTargets.put(name, target);
    }

    List<String> initOrder() {
        return initOrder;
    }

    Object destroyTarget(String name) {
        return destroyTargets.get(name);
    }
}
