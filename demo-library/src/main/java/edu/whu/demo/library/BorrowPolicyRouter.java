package edu.whu.demo.library;

public final class BorrowPolicyRouter {

    private final StudentBorrowPolicy studentPolicy;
    private final TeacherBorrowPolicy teacherPolicy;

    public BorrowPolicyRouter(StudentBorrowPolicy studentPolicy, TeacherBorrowPolicy teacherPolicy) {
        this.studentPolicy = studentPolicy;
        this.teacherPolicy = teacherPolicy;
    }

    public BorrowPolicy select(ReaderRole role) {
        return switch (role) {
            case STUDENT -> studentPolicy;
            case TEACHER -> teacherPolicy;
        };
    }
}