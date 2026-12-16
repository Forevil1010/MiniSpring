package edu.whu.demo.library;

public final class AvailableState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.AVAILABLE;
    }

    @Override
    public void borrow(Book book) {
        book.transitionTo(new BorrowedState());
    }

    @Override
    public void returnBook(Book book) {
        throw new BorrowRejectedException("cannot return book that is available: " + book.bookId());
    }
}