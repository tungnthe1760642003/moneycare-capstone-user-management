package com.management.user.exception;

import lombok.Getter;

@Getter
public class ValidationException extends RuntimeException {
    private final String field;
    private final String errorCode;

    public ValidationException(String field, String message, String errorCode) {
        super(message);
        this.field = field;
        this.errorCode = errorCode;
    }

    public ValidationException(String message, String errorCode) {
        super(message);
        this.field = null;
        this.errorCode = errorCode;
    }
}
