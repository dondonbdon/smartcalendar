package dev.bti.smart_calendar.services.events.exceptions;

import dev.bti.smart_calendar.common.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class EventException extends ApiException {

    public EventException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public static EventException EVENT_NOT_FOUND() {
        return new EventException(
                "EVENT_NOT_FOUND", 
                "The requested event could not be found", 
                HttpStatus.NOT_FOUND
        );
    }

    public static EventException CALENDAR_NOT_FOUND() {
        return new EventException(
                "CALENDAR_NOT_FOUND", 
                "The target calendar could not be found", 
                HttpStatus.NOT_FOUND
        );
    }

    public static EventException FORBIDDEN(String message) {
        return new EventException(
                "EVENT_FORBIDDEN", 
                message, 
                HttpStatus.FORBIDDEN
        );
    }
}