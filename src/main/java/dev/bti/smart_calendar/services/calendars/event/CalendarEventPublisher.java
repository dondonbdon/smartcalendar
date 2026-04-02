package dev.bti.smart_calendar.services.calendars.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class CalendarEventPublisher {

    private static final String TOPIC = "calendar-events";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public Mono<Void> publish(CalendarEvent event) {
        event.setTimestamp(LocalDateTime.now());
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(event))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(json -> {
                    log.info("Publishing CalendarEvent {} for calendar {}", event.getType(), event.getCalendarId());
                    return Mono.fromFuture(() -> kafkaTemplate.send(TOPIC, event.getCalendarId(), json));
                })
                .doOnError(e -> log.error("Failed to publish CalendarEvent", e))
                .then();
    }
}