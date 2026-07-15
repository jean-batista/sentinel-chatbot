package com.jeanbatista.sentinel.exceptions;

public class AuthenticationInactiveUserException extends RuntimeException {
    public AuthenticationInactiveUserException(String message) {
        super(message);
    }
}
