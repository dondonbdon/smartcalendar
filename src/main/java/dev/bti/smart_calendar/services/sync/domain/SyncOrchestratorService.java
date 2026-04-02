package dev.bti.smart_calendar.services.sync.domain;

import dev.bti.smart_calendar.services.sync.constants.SyncStatus;
import dev.bti.smart_calendar.services.sync.event.SyncCommandEvent;
import dev.bti.smart_calendar.services.sync.event.SyncCommandPublisher; // Import the publisher!
import dev.bti.smart_calendar.services.sync.exceptions.SyncException;
import dev.bti.smart_calendar.services.sync.persistence.SyncJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class SyncOrchestratorService {

    private final SyncJobRepository syncJobRepository;

    private final SyncCommandPublisher commandPublisher;

    public Mono<Void> requestImmediateSync(String userId, String calendarId) {
        return syncJobRepository.findById(calendarId)
                .defaultIfEmpty(SyncJobEntity.builder().id(calendarId).userId(userId).status(SyncStatus.IDLE).build())
                .flatMap(job -> {
                    if (job.getStatus() == SyncStatus.RUNNING) {
                        return Mono.error(SyncException.SYNC_ALREADY_IN_PROGRESS());
                    }

                    return sendSyncCommand(calendarId, userId, true);
                });
    }

    public Mono<Void> dispatchScheduledSync(SyncJobEntity job) {
        log.debug("Dispatching scheduled sync command for calendar {}", job.getId());
        return sendSyncCommand(job.getId(), job.getUserId(), false);
    }

    private Mono<Void> sendSyncCommand(String calendarId, String userId, boolean force) {
        SyncCommandEvent event = SyncCommandEvent.builder()
                .calendarId(calendarId)
                .userId(userId)
                .force(force)
                .timestamp(Instant.now())
                .build();

        return commandPublisher.publish(event);
    }
}