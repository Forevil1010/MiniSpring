package edu.whu.demo.library;

public final class BorrowedState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.BORROWED;
    }

    @Override
    public void borrow(Book book) {
        throw new BorrowRejectedException("book already borrowed: " + book.bookId());
    }

    @Override
    public void returnBook(Book book) {
        book.transitionTo(new AvailableState());
    }
}