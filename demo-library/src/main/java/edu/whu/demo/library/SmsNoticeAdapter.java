package edu.whu.demo.library;

public final class SmsNoticeAdapter implements NoticeSender {

    private final LegacySmsClient legacySmsClient;

    public SmsNoticeAdapter() {
        this.legacySmsClient = new LegacySmsClient();
    }

    SmsNoticeAdapter(LegacySmsClient legacySmsClient) {
        this.legacySmsClient = legacySmsClient;
    }

    public LegacySmsClient legacySmsClient() {
        return legacySmsClient;
    }

    @Override
    public void send(String recipient, String message) {
        if (!legacySmsClient.pushText(recipient, message)) {
            throw new NotificationFailedException("sms push failed for recipient: " + recipient);
        }
    }
}