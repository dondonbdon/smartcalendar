package dev.bti.smart_calendar.services.auth.exceptions;

import lombok.Getter;
import java.util.Collections;
import java.util.List;

@Getter
public class AuthenticationValidationException extends AuthenticationException {

    private final List<String> errors;

    public AuthenticationValidationException(String code, String message) {
        super(code, message, org.springframework.http.HttpStatus.BAD_REQUEST);
        this.errors = Collections.singletonList(message);
    }

    public AuthenticationValidationException(String code, List<String> errors) {
        super(code, String.join("; ", errors), org.springframework.http.HttpStatus.BAD_REQUEST);
        this.errors = errors;
    }

    public static AuthenticationValidationException MISSING_CREDENTIALS() {
        return new AuthenticationValidationException(
                "MISSING_CREDENTIALS",
                "Username and password must be provided"
        );
    }

    public static AuthenticationValidationException INVALID_FORMAT() {
        return new AuthenticationValidationException(
                "INVALID_CREDENTIALS_FORMAT",
                "Username or password format is invalid"
        );
    }

    public static AuthenticationValidationException MULTI_ERRORS(List<String> errors) {
        return new AuthenticationValidationException(
                "AUTHENTICATION_VALIDATION_FAILED",
                errors
        );
    }
}