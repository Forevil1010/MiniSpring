package edu.whu.demo.library;

import edu.whu.minispring.MiniApplicationContext;
import edu.whu.minispring.ScopeType;

public final class LibraryContainerSetup {

    private LibraryContainerSetup() {
    }

    private static void registerSharedBeans(MiniApplicationContext ctx) {
        ctx.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
        ctx.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        ctx.register("studentBorrowPolicy", StudentBorrowPolicy.class, ScopeType.SINGLETON);
        ctx.register("teacherBorrowPolicy", TeacherBorrowPolicy.class, ScopeType.SINGLETON);
        ctx.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        ctx.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        ctx.register("noticeListener", NoticeListener.class, ScopeType.SINGLETON);
        ctx.register("auditListener", AuditListener.class, ScopeType.SINGLETON);
        ctx.register("standardBorrowWorkflow", StandardBorrowWorkflow.class, ScopeType.SINGLETON);
        ctx.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
    }

    private static void wireEventListeners(MiniApplicationContext ctx) {
        BorrowEventPublisher publisher = (BorrowEventPublisher) ctx.getBean("borrowEventPublisher");
        NoticeListener noticeListener = (NoticeListener) ctx.getBean("noticeListener");
        AuditListener auditListener = (AuditListener) ctx.getBean("auditListener");
        publisher.addListener(noticeListener);
        publisher.addListener(auditListener);
    }

    public static MiniApplicationContext openWithEmail() {
        MiniApplicationContext ctx = new MiniApplicationContext();
        registerSharedBeans(ctx);
        ctx.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
        ctx.start();
        wireEventListeners(ctx);
        return ctx;
    }

    public static MiniApplicationContext openWithSms() {
        MiniApplicationContext ctx = new MiniApplicationContext();
        registerSharedBeans(ctx);
        ctx.register("noticeSender", SmsNoticeAdapter.class, ScopeType.SINGLETON);
        ctx.start();
        wireEventListeners(ctx);
        return ctx;
    }
}