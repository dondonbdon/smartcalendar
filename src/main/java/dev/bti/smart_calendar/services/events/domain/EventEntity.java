package dev.bti.smart_calendar.services.events.domain;

import dev.bti.smart_calendar.services.events.constants.EventStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "events")
@CompoundIndexes({
        @CompoundIndex(name = "calendar_time_idx", def = "{'calendarId': 1, 'startTime': 1, 'endTime': 1}")
})
public class EventEntity {

    @Id
    private String id;

    @Indexed
    private String calendarId;

    @Indexed
    private String baseEventId;

    @Indexed
    private String externalId;

    private String title;
    private String description;
    private String location;
    private String timezone;
    private String rrule;
    private String createdByUserId;

    private EventStatus status;

    private boolean isAllDay;

    private Instant startTime;
    private Instant endTime;

    private Instant recurrenceId;
    private Instant createdAt;
    private Instant updatedAt;

    @Builder.Default
    private List<Instant> exDates = new ArrayList<>();
}