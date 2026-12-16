package edu.whu.demo.library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LibraryDomainTest {

    private static final class Fixture {
        final BookCatalog catalog = new BookCatalog();
        final BorrowRecordStore recordStore = new BorrowRecordStore();
        final BorrowEventPublisher publisher = new BorrowEventPublisher();
        final NoticeListener noticeListener;
        final AuditListener auditListener = new AuditListener();
        final LibraryService service;

        Fixture(NoticeSender noticeSender) {
            noticeListener = new NoticeListener(noticeSender);
            publisher.addListener(noticeListener);
            publisher.addListener(auditListener);

            BorrowPolicyRouter router = new BorrowPolicyRouter(
                    new StudentBorrowPolicy(),
                    new TeacherBorrowPolicy());
            StandardBorrowWorkflow workflow = new StandardBorrowWorkflow(
                    catalog, recordStore, router, publisher);
            service = new LibraryService(workflow, catalog);
        }
    }

  private Fixture emailFixture() {
        return new Fixture(new EmailNoticeSender());
    }

    @Test
    void t15_b01_l01_studentBorrowsAvailableBook() {
        Fixture fx = emailFixture();
        fx.catalog.add(new Book("B-001", new AvailableState()));

        BorrowRecord record = fx.service.borrow("stu-01", ReaderRole.STUDENT, "B-001");

        assertEquals("stu-01", record.readerId());
        assertEquals("B-001", record.bookId());
        assertEquals(14, record.loanDays());
        assertEquals(BookStatus.BORROWED, fx.catalog.findById("B-001").orElseThrow().status());
        assertEquals(1, fx.recordStore.size());
    }

    @Test
    void l02_teacherBorrowsAnotherBookWithThirtyDays() {
        Fixture fx = emailFixture();
        fx.catalog.add(new Book("B-002", new AvailableState()));

        BorrowRecord record = fx.service.borrow("tea-01", ReaderRole.TEACHER, "B-002");

        assertEquals(30, record.loanDays());
        assertEquals(BookStatus.BORROWED, fx.catalog.findById("B-002").orElseThrow().status());
        assertEquals(1, fx.recordStore.size());
    }

    @Test
    void b04_l03_reborrowBorrowedBookRejected() {
        Fixture fx = emailFixture();
        fx.catalog.add(new Book("B-001", new AvailableState()));
        fx.service.borrow("stu-01", ReaderRole.STUDENT, "B-001");

        int recordsBefore = fx.recordStore.size();
        int auditBefore = fx.auditListener.getReceivedCount();

        assertThrows(BorrowRejectedException.class,
                () -> fx.service.borrow("stu-02", ReaderRole.STUDENT, "B-001"));

        assertEquals(BookStatus.BORROWED, fx.catalog.findById("B-001").orElseThrow().status());
        assertEquals(recordsBefore, fx.recordStore.size());
        assertEquals(auditBefore, fx.auditListener.getReceivedCount());
    }

    @Test
    void l04_borrowMaintenanceBookRejected() {
        Fixture fx = emailFixture();
        fx.catalog.add(new Book("B-003", new MaintenanceState()));

        assertThrows(BorrowRejectedException.class,
                () -> fx.service.borrow("stu-01", ReaderRole.STUDENT, "B-003"));

        assertEquals(BookStatus.MAINTENANCE, fx.catalog.findById("B-003").orElseThrow().status());
        assertEquals(0, fx.recordStore.size());
        assertEquals(0, fx.auditListener.getReceivedCount());
    }

    @Test
    void b05_l05_returnBorrowedThenReborrowAvailableRejectedCases() {
        Fixture fx = emailFixture();
        fx.catalog.add(new Book("B-001", new AvailableState()));
        fx.catalog.add(new Book("B-003", new MaintenanceState()));

        fx.service.borrow("stu-01", ReaderRole.STUDENT, "B-001");
        fx.service.returnBook("B-001");
        assertEquals(BookStatus.AVAILABLE, fx.catalog.findById("B-001").orElseThrow().status());

        BorrowRecord second = fx.service.borrow("stu-02", ReaderRole.STUDENT, "B-001");
        assertEquals(2, fx.recordStore.size());
        assertEquals("stu-02", second.readerId());

        assertThrows(BorrowRejectedException.class, () -> fx.service.returnBook("B-003"));
        fx.catalog.add(new Book("B-004", new AvailableState()));
        assertThrows(BorrowRejectedException.class, () -> fx.service.returnBook("B-004"));
    }

    @Test
    void t16_b06_listenersNotifiedOnSuccessNotOnFailure() {
        EmailNoticeSender email = new EmailNoticeSender();
        Fixture fx = new Fixture(email);
        fx.catalog.add(new Book("B-001", new AvailableState()));
        fx.catalog.add(new Book("B-002", new BorrowedState()));

        fx.service.borrow("stu-01", ReaderRole.STUDENT, "B-001");

        assertEquals(1, email.getSendCount());
        assertEquals(1, fx.auditListener.getReceivedCount());
        assertEquals("stu-01", email.getLastRecipient());
        assertEquals("借阅成功:B-001:14天", email.getLastMessage());

        assertThrows(BorrowRejectedException.class,
                () -> fx.service.borrow("stu-02", ReaderRole.STUDENT, "B-002"));

        assertEquals(1, email.getSendCount());
        assertEquals(1, fx.auditListener.getReceivedCount());
    }

    @Test
    void t17_l08_smsAdapterRecordsOrThrowsOnPushResult() {
        LegacySmsClient okClient = new LegacySmsClient(true);
        SmsNoticeAdapter okAdapter = new SmsNoticeAdapter(okClient);
        Fixture fxOk = new Fixture(okAdapter);
        fxOk.catalog.add(new Book("B-SMS", new AvailableState()));

        fxOk.service.borrow("reader-sms", ReaderRole.STUDENT, "B-SMS");

        assertEquals(1, okClient.getPushCount());
        assertEquals("reader-sms", okClient.getLastPhone());
        assertEquals("借阅成功:B-SMS:14天", okClient.getLastText());

        LegacySmsClient failClient = new LegacySmsClient(false);
        SmsNoticeAdapter failAdapter = new SmsNoticeAdapter(failClient);
        Fixture fxFail = new Fixture(failAdapter);
        fxFail.catalog.add(new Book("B-FAIL", new AvailableState()));

        assertThrows(NotificationFailedException.class,
                () -> fxFail.service.borrow("reader-fail", ReaderRole.TEACHER, "B-FAIL"));
        assertEquals(1, failClient.getPushCount());
    }
}