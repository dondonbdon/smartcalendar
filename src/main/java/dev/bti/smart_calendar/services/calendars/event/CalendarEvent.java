package dev.bti.smart_calendar.services.calendars.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEvent {
    private EventType type;
    private String calendarId;
    private String ownerId;
    private String targetUserId; // Used for sharing events
    private LocalDateTime timestamp;

    public enum EventType {
        CALENDAR_CREATED,
        CALENDAR_UPDATED,
        CALENDAR_DELETED,
        CALENDAR_SHARED,
        ACCESS_REVOKED
    }
}