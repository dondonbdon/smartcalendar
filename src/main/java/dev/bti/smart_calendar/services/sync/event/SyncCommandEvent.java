package dev.bti.smart_calendar.services.sync.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncCommandEvent {
    private String calendarId;
    private String userId;

    private boolean force;

    private Instant timestamp;
}