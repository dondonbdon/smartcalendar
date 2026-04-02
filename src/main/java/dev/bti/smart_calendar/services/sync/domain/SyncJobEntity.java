package dev.bti.smart_calendar.services.sync.domain;

import dev.bti.smart_calendar.services.sync.constants.SyncStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "sync_jobs")
public class SyncJobEntity {

    @Id
    private String id;
    private String userId;
    private String lastChecksum;
    private String errorMessage;

    private SyncStatus status;

    private Instant lastRun;
}