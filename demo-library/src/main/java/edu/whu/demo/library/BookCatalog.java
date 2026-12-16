package edu.whu.demo.library;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class BookCatalog {

    private final Map<String, Book> booksById = new HashMap<>();

    public void add(Book book) {
        booksById.put(book.bookId(), book);
    }

    public Optional<Book> findById(String bookId) {
        return Optional.ofNullable(booksById.get(bookId));
    }
}