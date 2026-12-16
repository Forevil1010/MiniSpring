package edu.whu.demo.library;

public final class StandardBorrowWorkflow extends AbstractBorrowWorkflow {

    public StandardBorrowWorkflow(
            BookCatalog catalog,
            BorrowRecordStore recordStore,
            BorrowPolicyRouter policyRouter,
            BorrowEventPublisher publisher) {
        super(catalog, recordStore, policyRouter, publisher);
    }

    @Override
    protected String decorateSuccessNote(BorrowRecord record) {
        return "借阅成功:" + record.bookId() + ":" + record.loanDays() + "天";
    }
}