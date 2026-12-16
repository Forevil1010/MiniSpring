package edu.whu.demo.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EmailNoticeSender implements NoticeSender {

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

    public String getLastRecipient() {
        return recipients.isEmpty() ? null : recipients.get(recipients.size() - 1);
    }

    public String getLastMessage() {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }

    public List<String> recipients() {
        return Collections.unmodifiableList(recipients);
    }

    public List<String> messages() {
        return Collections.unmodifiableList(messages);
    }
}