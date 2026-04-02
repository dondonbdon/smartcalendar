package dev.bti.smart_calendar.services.sync.api;

import dev.bti.smart_calendar.common.dto.SuccessResponse;
import dev.bti.smart_calendar.services.sync.api.dto.SyncStatusDto;
import dev.bti.smart_calendar.services.sync.constants.SyncStatus;
import dev.bti.smart_calendar.services.sync.domain.SyncJobEntity;
import dev.bti.smart_calendar.services.sync.domain.SyncOrchestratorService;
import dev.bti.smart_calendar.services.sync.persistence.SyncJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/calendars/{calendarId}/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncOrchestratorService orchestratorService;
    private final SyncJobRepository syncJobRepository;

    @PostMapping
    public Mono<ResponseEntity<SuccessResponse<?>>> triggerManualSync(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId) {

        return orchestratorService.requestImmediateSync(userId, calendarId)
                .then(Mono.just(ResponseEntity.status(HttpStatus.ACCEPTED).body(
                        SuccessResponse.<Void>builder()
                                .success(true)
                                .message("Background sync triggered successfully")
                                .build()
                )));
    }

    @GetMapping("/status")
    public Mono<ResponseEntity<SuccessResponse<?>>> getSyncStatus(@PathVariable String calendarId) {
        return syncJobRepository.findById(calendarId)
                .defaultIfEmpty(SyncJobEntity.builder()
                        .id(calendarId)
                        .status(SyncStatus.IDLE)
                        .build())
                .map(SyncStatusDto::fromEntity)
                .map(statusDto -> ResponseEntity.ok(
                        SuccessResponse.<SyncStatusDto>builder()
                                .success(true)
                                .message("Sync status retrieved successfully")
                                .payload(statusDto)
                                .build()
                ));
    }
}