package edu.whu.minispring.internal;

import java.util.ArrayList;
import java.util.List;

public final class MonitorTrace {
    private List<String> current = new ArrayList<>();
    private List<String> last = List.of();

    void begin() {
        current = new ArrayList<>();
    }

    void mark(String event) {
        current.add(event);
    }

    void end() {
        last = List.copyOf(current);
    }

    public List<String> last() {
        return last;
    }
}
