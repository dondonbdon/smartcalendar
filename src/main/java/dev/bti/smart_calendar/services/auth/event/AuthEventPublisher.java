package dev.bti.smart_calendar.services.auth.event;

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
public class AuthEventPublisher {

    private static final String AUTH_EVENTS_TOPIC = "auth-events";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public Mono<Void> publish(AuthEvent event) {
        event.setTimestamp(LocalDateTime.now());

        return Mono.fromCallable(() -> objectMapper.writeValueAsString(event)).subscribeOn(Schedulers.boundedElastic()).flatMap(json -> {
            log.info("Publishing AuthEvent {} for user {}", event.getType(), event.getUserId());
            return Mono.fromFuture(() -> kafkaTemplate.send(AUTH_EVENTS_TOPIC, event.getUserId(), json));
        }).doOnSuccess(r -> log.info("Successfully published AuthEvent {} for user {}", event.getType(), event.getUserId())).doOnError(e -> log.error("Failed to publish AuthEvent for user {}", event.getUserId(), e)).then();
    }
}