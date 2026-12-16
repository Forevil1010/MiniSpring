package edu.whu.demo.venue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CampusNoticeSender implements NoticeSender {
    private final List<String> recipients = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        recipients.add(recipient);
        messages.add(message);
    }

    public int getSendCount() {
        return recipients.size();
    }

    public List<String> recipients() {
        return Collections.unmodifiableList(recipients);
    }

    public List<String> messages() {
        return Collections.unmodifiableList(messages);
    }
}
