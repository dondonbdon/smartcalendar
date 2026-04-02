package dev.bti.smart_calendar.services.events.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class CalendarItemEventListener {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "calendar-item-events", groupId = "event-service-group")
    public void handleItemEvent(String json) {
        try {
            CalendarItemEvent event = objectMapper.readValue(json, CalendarItemEvent.class);
            log.info("Received {} for event {} in calendar {}", event.getType(), event.getEventId(), event.getCalendarId());
            // Good place to trigger push notifications to other users sharing the calendar!
        } catch (Exception e) {
            log.error("Failed to process CalendarItemEvent", e);
        }
    }
}