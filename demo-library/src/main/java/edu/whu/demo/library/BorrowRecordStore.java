package edu.whu.demo.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BorrowRecordStore {

    private final List<BorrowRecord> records = new ArrayList<>();

    public void add(BorrowRecord record) {
        records.add(record);
    }

    public int size() {
        return records.size();
    }

    public List<BorrowRecord> records() {
        return Collections.unmodifiableList(records);
    }
}