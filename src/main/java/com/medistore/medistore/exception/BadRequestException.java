package com.medistore.medistore.exception;

// No @ResponseStatus here—Global handler controls status
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
