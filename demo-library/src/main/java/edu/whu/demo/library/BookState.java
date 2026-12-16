package edu.whu.demo.library;

public interface BookState {

    BookStatus status();

    void borrow(Book book);

    void returnBook(Book book);
}