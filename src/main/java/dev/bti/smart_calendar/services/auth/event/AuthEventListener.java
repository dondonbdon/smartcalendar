package dev.bti.smart_calendar.services.auth.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthEventListener {
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "auth-events", groupId = "auth-service")
    public void handleAuthEvent(String json) {
        try {
            AuthEvent event = objectMapper.readValue(json, AuthEvent.class);
            log.info("Received AuthEvent {} for user {}", event.getType(), event.getUserId());
        } catch (Exception e) {
            log.error("Failed to process AuthEvent", e);
        }
    }
}