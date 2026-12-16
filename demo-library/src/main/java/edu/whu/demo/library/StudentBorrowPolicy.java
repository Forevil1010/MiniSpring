package edu.whu.demo.library;

public final class StudentBorrowPolicy implements BorrowPolicy {

    @Override
    public int loanDays() {
        return 14;
    }
}