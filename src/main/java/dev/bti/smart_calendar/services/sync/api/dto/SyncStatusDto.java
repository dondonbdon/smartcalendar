package dev.bti.smart_calendar.services.sync.api.dto;

import dev.bti.smart_calendar.services.sync.constants.SyncStatus;
import dev.bti.smart_calendar.services.sync.domain.SyncJobEntity;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class SyncStatusDto {
    private String calendarId;
    private SyncStatus status;
    private Instant lastRun;
    private String errorMessage;

    public static SyncStatusDto fromEntity(SyncJobEntity entity) {
        if (entity == null) {
            return null;
        }
        return SyncStatusDto.builder()
                .calendarId(entity.getId())
                .status(entity.getStatus())
                .lastRun(entity.getLastRun())
                .errorMessage(entity.getErrorMessage())
                .build();
    }
}