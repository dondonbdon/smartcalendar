package dev.bti.smart_calendar.services.users.exceptions;

import dev.bti.smart_calendar.common.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class UserException extends ApiException {

    public UserException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public UserException(String code, String message, HttpStatus status, Throwable cause) {
        super(code, message, status, cause);
    }

    public static UserException USER_NOT_FOUND() {
        return new UserException(
                "USER_NOT_FOUND",
                "The requested user could not be found",
                HttpStatus.NOT_FOUND
        );
    }

    public static UserException USER_ALREADY_EXISTS() {
        return new UserException(
                "USER_ALREADY_EXISTS",
                "A user with this identifier already exists",
                HttpStatus.CONFLICT
        );
    }
}