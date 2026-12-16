package edu.whu.minispring.library;

import edu.whu.demo.library.AuditListener;
import edu.whu.demo.library.AvailableState;
import edu.whu.demo.library.Book;
import edu.whu.demo.library.BookCatalog;
import edu.whu.demo.library.BookStatus;
import edu.whu.demo.library.BorrowRecord;
import edu.whu.demo.library.BorrowRecordStore;
import edu.whu.demo.library.EmailNoticeSender;
import edu.whu.demo.library.SmsNoticeAdapter;
import edu.whu.demo.library.LibraryContainerSetup;
import edu.whu.demo.library.LibraryOperations;
import edu.whu.demo.library.LibraryService;
import edu.whu.demo.library.ReaderRole;
import edu.whu.minispring.MiniApplicationContext;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryIntegrationTest {

    @Test
    void l06_t18_borrowThroughContainerWithProxyAndTrace() {
        try (MiniApplicationContext ctx = LibraryContainerSetup.openWithEmail()) {
            LibraryOperations service = ctx.getBean(LibraryOperations.class);

            assertTrue(Proxy.isProxyClass(service.getClass()), "libraryService should be a JDK proxy");

            BookCatalog catalog = (BookCatalog) ctx.getBean("bookCatalog");
            catalog.add(new Book("B-001", new AvailableState()));

            BorrowRecord record = service.borrow("stu-01", ReaderRole.STUDENT, "B-001");

            assertEquals("stu-01", record.readerId());
            assertEquals("B-001", record.bookId());
            assertEquals(14, record.loanDays());
            assertEquals(BookStatus.BORROWED, catalog.findById("B-001").orElseThrow().status());

            BorrowRecordStore store = (BorrowRecordStore) ctx.getBean("borrowRecordStore");
            assertEquals(1, store.size());

            AuditListener audit = (AuditListener) ctx.getBean("auditListener");
            assertEquals(1, audit.getReceivedCount());

            EmailNoticeSender email = (EmailNoticeSender) ctx.getBean("noticeSender");
            assertEquals(1, email.getSendCount());
            assertEquals("stu-01", email.getLastRecipient());
            assertEquals("借阅成功:B-001:14天", email.getLastMessage());

            List<String> trace = ctx.lastMonitorTrace();
            assertEquals(
                    List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                    trace);
        }
    }

    @Test
    void b07_getBeanByConcreteLibraryServiceTypeFailsWhenProxied() {
        try (MiniApplicationContext ctx = LibraryContainerSetup.openWithEmail()) {
            assertThrows(BeanTypeMismatchException.class, () -> ctx.getBean(LibraryService.class));
            ctx.getBean(LibraryOperations.class);
        }
    }

    @Test
    void l07_smsChannelNotifiesThroughLegacyAdapter() {
        try (MiniApplicationContext ctx = LibraryContainerSetup.openWithSms()) {
            LibraryOperations service = ctx.getBean(LibraryOperations.class);

            BookCatalog catalog = (BookCatalog) ctx.getBean("bookCatalog");
            catalog.add(new Book("B-SMS", new AvailableState()));

            BorrowRecord record = service.borrow("reader-007", ReaderRole.TEACHER, "B-SMS");

            assertEquals(30, record.loanDays());

            SmsNoticeAdapter smsAdapter = (SmsNoticeAdapter) ctx.getBean("noticeSender");
            var smsClient = smsAdapter.legacySmsClient();
            assertEquals(1, smsClient.getPushCount());
            assertEquals("reader-007", smsClient.getLastPhone());
            assertEquals("借阅成功:B-SMS:30天", smsClient.getLastText());

            assertThrows(BeanTypeMismatchException.class, () -> ctx.getBean(LibraryService.class));
            assertTrue(Proxy.isProxyClass(ctx.getBean(LibraryOperations.class).getClass()));
        }
    }
}