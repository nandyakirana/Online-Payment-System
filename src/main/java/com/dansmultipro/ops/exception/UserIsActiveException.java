package com.dansmultipro.ops.exception;

public class UserIsActiveException extends RuntimeException {
    public UserIsActiveException(String message) {
        super(message);
    }
}
