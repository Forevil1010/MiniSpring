package edu.whu.demo.library;

public interface LibraryOperations {
    BorrowRecord borrow(String readerId, ReaderRole role, String bookId);

    void returnBook(String bookId);
}
