package dev.bti.smart_calendar.services.events.api.dto;

import dev.bti.smart_calendar.services.events.domain.EventEntity;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class EventDto {
    private String id;
    private String calendarId;
    private String title;
    private String description;
    private String location;
    private String status;
    private boolean isAllDay;
    private Instant startTime;
    private Instant endTime;
    private String timezone;
    private String rrule;
    private List<Instant> exDates;
    private String baseEventId;
    private Instant recurrenceId;
    private Instant updatedAt;

    public static EventDto fromEntity(EventEntity entity) {
        return EventDto.builder()
                .id(entity.getId())
                .calendarId(entity.getCalendarId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .location(entity.getLocation())
                .status(entity.getStatus() != null ? entity.getStatus().name() : null)
                .isAllDay(entity.isAllDay())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .timezone(entity.getTimezone())
                .rrule(entity.getRrule())
                .exDates(entity.getExDates())
                .baseEventId(entity.getBaseEventId())
                .recurrenceId(entity.getRecurrenceId())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}