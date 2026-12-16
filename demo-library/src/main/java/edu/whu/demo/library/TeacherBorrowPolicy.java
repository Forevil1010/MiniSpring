package edu.whu.demo.library;

public final class TeacherBorrowPolicy implements BorrowPolicy {

    @Override
    public int loanDays() {
        return 30;
    }
}