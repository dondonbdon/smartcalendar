package dev.bti.smart_calendar.common.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    /**
     * Base constructor with code, message, and status
     */
    public ApiException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    /**
     * Constructor with cause
     */
    public ApiException(String code, String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.status = status;
    }

    /**
     * Default generic error
     */
    public static ApiException DEFAULT(String message) {
        return new ApiException("INTERNAL_ERROR", message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Convenience factory with code only
     */
    public static ApiException ofCode(String code, String message, HttpStatus status) {
        return new ApiException(code, message, status);
    }
}