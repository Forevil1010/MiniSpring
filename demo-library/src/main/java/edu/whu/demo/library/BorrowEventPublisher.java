package edu.whu.demo.library;

import java.util.ArrayList;
import java.util.List;

public final class BorrowEventPublisher {

    private final List<BorrowEventListener> listeners = new ArrayList<>();

    public void addListener(BorrowEventListener listener) {
        listeners.add(listener);
    }

    public void publish(BorrowSucceededEvent event) {
        for (BorrowEventListener listener : listeners) {
            listener.onBorrowSucceeded(event);
        }
    }
}