package com.example.findmentor.backend.common.exception;



public class SelfBlockNotAllowedException extends RuntimeException {

    public SelfBlockNotAllowedException(String message) {
        super(message);
    }
}