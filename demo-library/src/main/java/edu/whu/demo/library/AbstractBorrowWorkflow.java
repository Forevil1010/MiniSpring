package edu.whu.demo.library;

public abstract class AbstractBorrowWorkflow {

    private final BookCatalog catalog;
    private final BorrowRecordStore recordStore;
    private final BorrowPolicyRouter policyRouter;
    private final BorrowEventPublisher publisher;

    protected AbstractBorrowWorkflow(
            BookCatalog catalog,
            BorrowRecordStore recordStore,
            BorrowPolicyRouter policyRouter,
            BorrowEventPublisher publisher) {
        this.catalog = catalog;
        this.recordStore = recordStore;
        this.policyRouter = policyRouter;
        this.publisher = publisher;
    }

    public final BorrowRecord borrow(String readerId, ReaderRole role, String bookId) {
        Book book = catalog.findById(bookId)
                .orElseThrow(() -> new BorrowRejectedException("book not found: " + bookId));

        if (book.status() != BookStatus.AVAILABLE) {
            book.borrowOut();
        }

        int loanDays = policyRouter.select(role).loanDays();
        book.borrowOut();

        BorrowRecord record = new BorrowRecord(readerId, bookId, loanDays);
        recordStore.add(record);

        String successNote = decorateSuccessNote(record);
        publisher.publish(new BorrowSucceededEvent(readerId, bookId, loanDays, successNote, record));

        return record;
    }

    protected abstract String decorateSuccessNote(BorrowRecord record);
}