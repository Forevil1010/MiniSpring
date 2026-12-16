package edu.whu.demo.venue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class VenueStore {
    private final List<String> records = new ArrayList<>();

    public void add(String record) {
        records.add(record);
    }

    public int getRegisteredCount() {
        return records.size();
    }

    public List<String> records() {
        return Collections.unmodifiableList(records);
    }
}
