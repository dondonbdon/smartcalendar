package dev.bti.smart_calendar.services.events.event;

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
public class CalendarItemEventPublisher {

    private static final String TOPIC = "calendar-item-events";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public Mono<Void> publish(CalendarItemEvent event) {
        event.setTimestamp(LocalDateTime.now());
        
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(event))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(json -> {
                    log.info("Publishing {} for event {}", event.getType(), event.getEventId());
                    // Using calendarId as the routing key so events for the same calendar stay ordered
                    return Mono.fromFuture(() -> kafkaTemplate.send(TOPIC, event.getCalendarId(), json));
                })
                .doOnError(e -> log.error("Failed to publish CalendarItemEvent", e))
                .then();
    }
}