package dev.bti.smart_calendar.services.events.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarItemEvent {

    private EventType type;
    private String eventId;
    private String calendarId;
    private String userId; // The user who performed the action
    private LocalDateTime timestamp;

    public enum EventType {
        EVENT_CREATED,
        EVENT_UPDATED,
        EVENT_DELETED,
        EVENT_OVERRIDDEN // Fired when a single instance of a recurring series is modified
    }
}