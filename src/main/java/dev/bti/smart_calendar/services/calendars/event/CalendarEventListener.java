package dev.bti.smart_calendar.services.calendars.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class CalendarEventListener {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "calendar-events", groupId = "calendar-service")
    public void handleCalendarEvent(String json) {
        try {
            CalendarEvent event = objectMapper.readValue(json, CalendarEvent.class);
            log.info("Received CalendarEvent {} for calendar {}", event.getType(), event.getCalendarId());
        } catch (Exception e) {
            log.error("Failed to process CalendarEvent", e);
        }
    }
}