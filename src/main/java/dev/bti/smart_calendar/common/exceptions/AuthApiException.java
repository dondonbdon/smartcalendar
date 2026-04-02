package dev.bti.smart_calendar.common.exceptions;

import dev.bti.smart_calendar.common.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class AuthApiException extends ApiException {

    public AuthApiException(String code, String message) {
        super(code, message, HttpStatus.UNAUTHORIZED);
    }

    public AuthApiException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public AuthApiException(String code, String message, HttpStatus status, Throwable cause) {
        super(code, message, status, cause);
    }
}