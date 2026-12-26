package com.example.findmentor.backend.common.exception;


public class FavoriteAlreadyExistsException extends RuntimeException {

    public FavoriteAlreadyExistsException(String message) {
        super(message);
    }
}