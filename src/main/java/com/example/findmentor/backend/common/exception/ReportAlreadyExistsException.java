package com.example.findmentor.backend.common.exception;

public class ReportAlreadyExistsException extends RuntimeException {

    public ReportAlreadyExistsException(String message) {
        super(message);
    }
}