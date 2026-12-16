package edu.whu.demo.library;

import edu.whu.minispring.annotation.Qualifier;

public final class NoticeListener implements BorrowEventListener {

    private final NoticeSender noticeSender;

    public NoticeListener(@Qualifier("noticeSender") NoticeSender noticeSender) {
        this.noticeSender = noticeSender;
    }

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        noticeSender.send(event.readerId(), event.successNote());
    }
}