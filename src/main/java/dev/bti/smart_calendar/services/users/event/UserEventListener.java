package dev.bti.smart_calendar.services.users.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventListener {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "user-events", groupId = "user-service")
    public void handleUserEvent(String json) {
        try {
            UserEvent event = objectMapper.readValue(json, UserEvent.class);
            log.info("Received UserEvent {} for user {}", event.getType(), event.getUserId());
        } catch (Exception e) {
            log.error("Failed to process UserEvent", e);
        }
    }
}