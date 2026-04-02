package dev.bti.smart_calendar.services.sync.mapper;

import biweekly.Biweekly;
import biweekly.ICalendar;
import biweekly.component.VEvent;
import biweekly.property.DateEnd;
import biweekly.property.DateStart;
import dev.bti.smart_calendar.services.events.constants.EventStatus;
import dev.bti.smart_calendar.services.events.domain.EventEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class IcsParser {

    /**
     * Parses a raw ICS string and converts it into a list of EventEntities.
     */
    public List<EventEntity> parseIcsToEvents(String calendarId, String userId, String icsContent) {
        List<EventEntity> parsedEvents = new ArrayList<>();

        try {
            ICalendar ical = Biweekly.parse(icsContent).first();

            if (ical == null || ical.getEvents().isEmpty()) {
                log.warn("Parsed ICS file for calendar {} was empty or invalid", calendarId);
                return parsedEvents;
            }

            for (VEvent vevent : ical.getEvents()) {
                parsedEvents.add(mapToEntity(vevent, calendarId, userId));
            }

        } catch (Exception e) {
            log.error("Failed to parse ICS content for calendar {}", calendarId, e);
        }

        return parsedEvents;
    }

    private EventEntity mapToEntity(VEvent vevent, String calendarId, String userId) {
        
        DateStart dateStart = vevent.getDateStart();
        DateEnd dateEnd = vevent.getDateEnd();

        return EventEntity.builder()
                .calendarId(calendarId)
                .createdByUserId(userId)
                
                .externalId(vevent.getUid() != null ? vevent.getUid().getValue() : null)
                
                .title(vevent.getSummary() != null ? vevent.getSummary().getValue() : "Untitled Event")
                .description(vevent.getDescription() != null ? vevent.getDescription().getValue() : null)
                .location(vevent.getLocation() != null ? vevent.getLocation().getValue() : null)
                .status(mapStatus(vevent.getStatus()))
                

                .isAllDay(dateStart != null && !dateStart.getValue().hasTime())
                .startTime(dateStart != null && dateStart.getValue() != null ? dateStart.getValue().toInstant() : null)
                .endTime(dateEnd != null && dateEnd.getValue() != null ? dateEnd.getValue().toInstant() : null)

                .timezone(dateStart != null && dateStart.getParameters().getTimezoneId() != null ? dateStart.getParameters().getTimezoneId() : "UTC")

                .rrule(vevent.getRecurrenceRule() != null ? vevent.getRecurrenceRule().getValue().toString() : null)
                .exDates(vevent.getExceptionDates() != null ? 
                        vevent.getExceptionDates().stream()
                                .flatMap(ex -> ex.getValues().stream())
                                .map(java.util.Date::toInstant)
                                .collect(Collectors.toList()) 
                        : new ArrayList<>())
                
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }


    private EventStatus mapStatus(biweekly.property.Status icsStatus) {
        if (icsStatus == null || icsStatus.getValue() == null) {
            return EventStatus.CONFIRMED;
        }
        
        String statusStr = icsStatus.getValue().toUpperCase();
        return switch (statusStr) {
            case "TENTATIVE" -> EventStatus.TENTATIVE;
            case "CANCELLED" -> EventStatus.CANCELLED;
            default -> EventStatus.CONFIRMED;
        };
    }
}