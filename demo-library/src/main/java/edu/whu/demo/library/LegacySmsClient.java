package edu.whu.demo.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LegacySmsClient {

    private final boolean pushResult;
    private final List<String> phones = new ArrayList<>();
    private final List<String> texts = new ArrayList<>();

    public LegacySmsClient() {
        this(true);
    }

    LegacySmsClient(boolean pushResult) {
        this.pushResult = pushResult;
    }

    public boolean pushText(String phone, String text) {
        phones.add(phone);
        texts.add(text);
        return pushResult;
    }

    public int getPushCount() {
        return phones.size();
    }

    public String getLastPhone() {
        return phones.isEmpty() ? null : phones.get(phones.size() - 1);
    }

    public String getLastText() {
        return texts.isEmpty() ? null : texts.get(texts.size() - 1);
    }

    public List<String> phones() {
        return Collections.unmodifiableList(phones);
    }

    public List<String> texts() {
        return Collections.unmodifiableList(texts);
    }
}