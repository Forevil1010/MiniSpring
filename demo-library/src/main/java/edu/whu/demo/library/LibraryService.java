package edu.whu.demo.library;

import edu.whu.minispring.annotation.Monitored;

public final class LibraryService implements LibraryOperations {

    private final AbstractBorrowWorkflow workflow;
    private final BookCatalog catalog;

    public LibraryService(AbstractBorrowWorkflow workflow, BookCatalog catalog) {
        this.workflow = workflow;
        this.catalog = catalog;
    }

    @Override
    @Monitored
    public BorrowRecord borrow(String readerId, ReaderRole role, String bookId) {
        return workflow.borrow(readerId, role, bookId);
    }

    @Override
    public void returnBook(String bookId) {
        Book book = catalog.findById(bookId)
                .orElseThrow(() -> new BorrowRejectedException("book not found: " + bookId));
        book.returnBack();
    }
}