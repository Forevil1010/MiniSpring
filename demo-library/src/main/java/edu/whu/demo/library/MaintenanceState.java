package edu.whu.demo.library;

public final class MaintenanceState implements BookState {

    @Override
    public BookStatus status() {
        return BookStatus.MAINTENANCE;
    }

    @Override
    public void borrow(Book book) {
        throw new BorrowRejectedException("book under maintenance: " + book.bookId());
    }

    @Override
    public void returnBook(Book book) {
        throw new BorrowRejectedException("cannot return book under maintenance: " + book.bookId());
    }
}