package com.ems.exception;

import org.springframework.http.HttpStatus;

/** Simple exception carrying an HTTP status, so controllers can throw
 *  meaningful errors and the GlobalExceptionHandler turns them into
 *  clean JSON responses instead of stack traces. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
