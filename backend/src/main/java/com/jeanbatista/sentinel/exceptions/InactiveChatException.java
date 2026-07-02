package com.jeanbatista.sentinel.exceptions;

public class InactiveChatException extends RuntimeException {
    public InactiveChatException(String message) {
        super(message);
    }
}
