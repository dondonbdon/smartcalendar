package dev.bti.smart_calendar.services.sync.scheduler;

import dev.bti.smart_calendar.services.sync.constants.SyncStatus;
import dev.bti.smart_calendar.services.sync.domain.SyncOrchestratorService;
import dev.bti.smart_calendar.services.sync.persistence.SyncJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "calendar.sync.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class SyncScheduler {

    private final SyncJobRepository syncJobRepository;
    private final SyncOrchestratorService orchestratorService;
    private final Random random = new Random();

    @Scheduled(fixedRateString = "${calendar.sync.scheduling.interval:1800000}")
    public void schedulePeriodicSync() {
        log.info("Waking up SyncScheduler to find idle jobs...");

        syncJobRepository.findAllByStatus(SyncStatus.IDLE)
                .flatMap(job -> {
                    int delaySeconds = random.nextInt(300);

                    return Mono.delay(Duration.ofSeconds(delaySeconds))
                            .then(orchestratorService.dispatchScheduledSync(job))
                            .onErrorResume(e -> {
                                log.error("Failed to dispatch sync for Job ID: {}", job.getId(), e);
                                return Mono.empty();
                            });
                }, 50)
                .subscribe(
                        _ -> {},
                        error -> log.error("CRITICAL: Sync scheduler pipeline crashed!", error),
                        () -> log.info("Finished evaluating all idle sync jobs for this cycle.")
                );
    }
}