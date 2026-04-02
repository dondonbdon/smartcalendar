package dev.bti.smart_calendar.services.sync.domain;

import dev.bti.smart_calendar.services.calendars.domain.CalendarEntity;
import dev.bti.smart_calendar.services.calendars.exceptions.CalendarException;
import dev.bti.smart_calendar.services.calendars.persistence.CalendarRepository;
import dev.bti.smart_calendar.services.events.domain.EventEntity;
import dev.bti.smart_calendar.services.events.persistence.EventRepository;
import dev.bti.smart_calendar.services.sync.constants.SyncStatus;
import dev.bti.smart_calendar.services.sync.event.SyncCommandEvent;
import dev.bti.smart_calendar.services.sync.integration.IcsClient;
import dev.bti.smart_calendar.services.sync.mapper.IcsParser;
import dev.bti.smart_calendar.services.sync.persistence.SyncJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.CRC32;

@Slf4j
@Service
@RequiredArgsConstructor
public class SyncProcessorService {

    private final SyncJobRepository syncJobRepository;
    private final CalendarRepository calendarRepository;
    private final EventRepository eventRepository;
    private final IcsClient icsClient;
    private final IcsParser icsParser = new IcsParser();

    public Mono<Void> executeSync(SyncCommandEvent command) {
        String calendarId = command.getCalendarId();

        return calendarRepository.findById(calendarId)
                .switchIfEmpty(Mono.error(CalendarException.NOT_FOUND()))
                .flatMap(calendar -> updateJobStatus(calendarId, SyncStatus.RUNNING, null)
                        .then(icsClient.fetchIcsContent(calendar.getSourceUrl()))
                        .flatMap(icsContent -> processIcsContent(calendar, command, icsContent))
                        .onErrorResume(error -> {
                            log.error("Sync failed for calendar {}", calendarId, error);
                            return updateJobStatus(calendarId, SyncStatus.FAILED, null).then(Mono.error(error));
                        }));
    }

    private Mono<Void> processIcsContent(CalendarEntity calendar, SyncCommandEvent command, String icsContent) {
        String newChecksum = calculateChecksum(icsContent);

        return syncJobRepository.findById(calendar.getId())
                .flatMap(job -> {
                    if (!command.isForce() && newChecksum.equals(job.getLastChecksum())) {
                        log.info("Checksum matched for calendar {}. Skipping DB updates.", calendar.getId());
                        return updateJobStatus(calendar.getId(), SyncStatus.IDLE, newChecksum);
                    }

                    List<EventEntity> parsedEvents = icsParser.parseIcsToEvents(calendar.getId(), command.getUserId(), icsContent);

                    return performDiffAndSave(calendar.getId(), parsedEvents)
                            .then(updateJobStatus(calendar.getId(), SyncStatus.IDLE, newChecksum));
                }).then();
    }

    private Mono<Void> performDiffAndSave(String calendarId, List<EventEntity> fetchedEvents) {
        return eventRepository.findAllByCalendarId(calendarId)
                .collectList()
                .flatMap(existingEvents -> {


                    Map<String, EventEntity> existingMap = existingEvents.stream()
                            .filter(e -> e.getExternalId() != null)
                            .collect(Collectors.toMap(EventEntity::getExternalId, e -> e));

                    List<EventEntity> toSave = new ArrayList<>();
                    Set<String> fetchedExternalIds = new HashSet<>();

                    for (EventEntity fetchedEvent : fetchedEvents) {
                        if (fetchedEvent.getExternalId() == null) {
                            continue;
                        }

                        fetchedExternalIds.add(fetchedEvent.getExternalId());
                        EventEntity existingLocal = existingMap.get(fetchedEvent.getExternalId());

                        if (existingLocal != null) {
                            fetchedEvent.setId(existingLocal.getId());
                            fetchedEvent.setCreatedAt(existingLocal.getCreatedAt());
                        }
                        toSave.add(fetchedEvent);
                    }

                    List<EventEntity> toDelete = existingEvents.stream()
                            .filter(e -> e.getExternalId() != null && !fetchedExternalIds.contains(e.getExternalId()))
                            .collect(Collectors.toList());

                    Mono<Void> saveOp = toSave.isEmpty() ? Mono.empty() : eventRepository.saveAll(toSave).then();
                    Mono<Void> deleteOp = toDelete.isEmpty() ? Mono.empty() : eventRepository.deleteAll(toDelete).then();

                    log.info("Sync diff for calendar {}: {} upserts, {} deletions", calendarId, toSave.size(), toDelete.size());

                    return Mono.when(saveOp, deleteOp);
                });
    }

    private Mono<SyncJobEntity> updateJobStatus(String calendarId, SyncStatus status, String checksum) {
        return syncJobRepository.findById(calendarId)
                .defaultIfEmpty(SyncJobEntity.builder().id(calendarId).build())
                .flatMap(job -> {
                    job.setStatus(status);
                    job.setLastRun(Instant.now());
                    if (checksum != null) {
                        job.setLastChecksum(checksum);
                    }
                    return syncJobRepository.save(job);
                });
    }

    private String calculateChecksum(String data) {
        CRC32 crc = new CRC32();
        crc.update(data.getBytes());
        return Long.toHexString(crc.getValue());
    }
}