package dev.bti.smart_calendar.services.sync.exceptions;

import dev.bti.smart_calendar.common.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class SyncException extends ApiException {

    public SyncException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public SyncException(String code, String message, HttpStatus status, Throwable cause) {
        super(code, message, status, cause);
    }

    public static SyncException SYNC_ALREADY_IN_PROGRESS() {
        return new SyncException(
                "SYNC_ALREADY_IN_PROGRESS",
                "A synchronization job is currently running for this calendar. Please wait for it to finish.",
                HttpStatus.CONFLICT // 409 Conflict is perfect for "resource is busy"
        );
    }

    public static SyncException EXTERNAL_SERVICE_UNAVAILABLE(String provider) {
        return new SyncException(
                "EXTERNAL_SERVICE_UNAVAILABLE",
                String.format("Failed to reach the external calendar provider: %s", provider),
                HttpStatus.SERVICE_UNAVAILABLE // 503 Service Unavailable
        );
    }

    public static SyncException INVALID_SYNC_DATA(String reason) {
        return new SyncException(
                "INVALID_SYNC_DATA",
                String.format("The data received from the external provider is invalid or corrupted: %s", reason),
                HttpStatus.UNPROCESSABLE_ENTITY // 422 Unprocessable Entity
        );
    }

    public static SyncException SYNC_JOB_NOT_FOUND() {
        return new SyncException(
                "SYNC_JOB_NOT_FOUND",
                "No synchronization configuration found for the requested calendar.",
                HttpStatus.NOT_FOUND // 404 Not Found
        );
    }
}