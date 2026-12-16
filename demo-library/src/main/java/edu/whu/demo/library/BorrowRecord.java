package edu.whu.demo.library;

public final class BorrowRecord {
    private final String readerId;
    private final String bookId;
    private final int loanDays;

    public BorrowRecord(String readerId, String bookId, int loanDays) {
        this.readerId = readerId;
        this.bookId = bookId;
        this.loanDays = loanDays;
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
}
