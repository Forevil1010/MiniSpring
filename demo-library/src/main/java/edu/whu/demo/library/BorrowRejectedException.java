package edu.whu.demo.library;

public class BorrowRejectedException extends RuntimeException {

    public BorrowRejectedException(String message) {
        super(message);
    }
}