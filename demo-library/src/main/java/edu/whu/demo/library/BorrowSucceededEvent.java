package edu.whu.demo.library;

public final class BorrowSucceededEvent {

    private final String readerId;
    private final String bookId;
    private final int loanDays;
    private final String successNote;
    private final BorrowRecord record;

    public BorrowSucceededEvent(String readerId, String bookId, int loanDays, String successNote, BorrowRecord record) {
        this.readerId = readerId;
        this.bookId = bookId;
        this.loanDays = loanDays;
        this.successNote = successNote;
        this.record = record;
    }

    public String readerId() {
        return readerId;
    }

    public String bookId() {
        return bookId;
    }

    public int loanDays() {
        return loanDays;
    }

    public String successNote() {
        return successNote;
    }

    public BorrowRecord record() {
        return record;
    }
}