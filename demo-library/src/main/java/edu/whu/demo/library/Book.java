package edu.whu.demo.library;

public final class Book {

    private final String bookId;
    private BookState currentState;

    public Book(String bookId, BookState initialState) {
        this.bookId = bookId;
        this.currentState = initialState;
    }

    public String bookId() {
        return bookId;
    }

    public BookStatus status() {
        return currentState.status();
    }

    public void borrowOut() {
        currentState.borrow(this);
    }

    public void returnBack() {
        currentState.returnBook(this);
    }

    void transitionTo(BookState newState) {
        this.currentState = newState;
    }
}