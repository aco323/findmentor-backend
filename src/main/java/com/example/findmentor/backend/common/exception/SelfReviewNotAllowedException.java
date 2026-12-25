package com.example.findmentor.backend.common.exception;

public class SelfReviewNotAllowedException extends RuntimeException {

    public SelfReviewNotAllowedException(String message) {
        super(message);
    }
}