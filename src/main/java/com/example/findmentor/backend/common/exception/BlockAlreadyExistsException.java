package com.example.findmentor.backend.common.exception;



public class BlockAlreadyExistsException extends RuntimeException {

    public BlockAlreadyExistsException(String message) {
        super(message);
    }
}