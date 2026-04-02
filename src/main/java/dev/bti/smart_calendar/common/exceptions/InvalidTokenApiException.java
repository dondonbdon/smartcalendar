package dev.bti.smart_calendar.common.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidTokenApiException extends AuthApiException {

    public InvalidTokenApiException() {
        super("INVALID_TOKEN", "Invalid or expired access token", HttpStatus.UNAUTHORIZED);
    }

    public InvalidTokenApiException(String message) {
        super("INVALID_TOKEN", message, HttpStatus.UNAUTHORIZED);
    }

    public InvalidTokenApiException(String message, Throwable cause) {
        super("INVALID_TOKEN", message, HttpStatus.UNAUTHORIZED, cause);
    }
}