package dev.bti.smart_calendar.services.calendars.exceptions;

import dev.bti.smart_calendar.common.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class CalendarException extends ApiException {

    public CalendarException(String code, String message, HttpStatus status) {
        super(code, message, status);
    }

    public static CalendarException NOT_FOUND() {
        return new CalendarException("CALENDAR_NOT_FOUND", "The requested calendar could not be found", HttpStatus.NOT_FOUND);
    }

    public static CalendarException FORBIDDEN(String message) {
        return new CalendarException("CALENDAR_FORBIDDEN", message, HttpStatus.FORBIDDEN);
    }
}