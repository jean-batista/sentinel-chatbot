package com.jeanbatista.sentinel.exceptions;

public class BusinessInactiveUserException extends RuntimeException {
    public BusinessInactiveUserException(String message) {
        super(message);
    }
}
