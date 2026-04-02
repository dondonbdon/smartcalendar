package dev.bti.smart_calendar.services.sync.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class SyncCommandPublisher {

    public static final String SYNC_COMMANDS_TOPIC = "calendar-sync-commands";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public Mono<Void> publish(SyncCommandEvent event) {
        event.setTimestamp(Instant.now());

        return Mono.fromCallable(() -> objectMapper.writeValueAsString(event))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(json -> {
                    log.info("Publishing SyncCommand for calendar {} (force={})", event.getCalendarId(), event.isForce());
                    return Mono.fromFuture(() -> kafkaTemplate.send(SYNC_COMMANDS_TOPIC, event.getCalendarId(), json));
                })
                .doOnError(e -> log.error("Failed to publish SyncCommandEvent for calendar {}", event.getCalendarId(), e))
                .then();
    }
}