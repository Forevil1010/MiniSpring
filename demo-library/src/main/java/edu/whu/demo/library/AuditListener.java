package edu.whu.demo.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AuditListener implements BorrowEventListener {

    private final List<BorrowSucceededEvent> received = new ArrayList<>();

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        received.add(event);
    }

    public int getReceivedCount() {
        return received.size();
    }

    public List<BorrowSucceededEvent> receivedEvents() {
        return Collections.unmodifiableList(received);
    }
}