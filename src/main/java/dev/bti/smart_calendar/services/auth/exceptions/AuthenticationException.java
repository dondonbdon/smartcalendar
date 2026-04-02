package dev.bti.smart_calendar.services.auth.exceptions;

import dev.bti.smart_calendar.common.exceptions.ApiException;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.List;

@Getter
public class AuthenticationException extends ApiException {

    private final List<String> errors;

    public AuthenticationException(String code, String message, HttpStatus status) {
        super(code, message, status);
        this.errors = Collections.singletonList(message);
    }

    public AuthenticationException(String code, List<String> errors, HttpStatus status) {
        super(code, String.join("; ", errors), status);
        this.errors = errors;
    }

    public static AuthenticationException INVALID_CREDENTIALS() {
        return new AuthenticationException(
                "INVALID_CREDENTIALS",
                "The username or password provided is incorrect",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static AuthenticationException ACCOUNT_LOCKED() {
        return new AuthenticationException(
                "ACCOUNT_LOCKED",
                "The account is locked due to multiple failed login attempts",
                HttpStatus.FORBIDDEN
        );
    }

    public static AuthenticationException TOKEN_EXPIRED() {
        return new AuthenticationException(
                "TOKEN_EXPIRED",
                "Authentication token has expired",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static AuthenticationException TOKEN_INVALID() {
        return new AuthenticationException(
                "TOKEN_INVALID",
                "Authentication token is invalid",
                HttpStatus.UNAUTHORIZED
        );
    }

    public static AuthenticationException MULTI_ERRORS(List<String> errors) {
        return new AuthenticationException(
                "AUTHENTICATION_FAILED",
                errors,
                HttpStatus.UNAUTHORIZED
        );
    }
}