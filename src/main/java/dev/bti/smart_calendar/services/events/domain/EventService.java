package dev.bti.smart_calendar.services.events.domain;

import dev.bti.smart_calendar.services.calendars.domain.CalendarEntity;
import dev.bti.smart_calendar.services.calendars.constants.CalendarRole;
import dev.bti.smart_calendar.services.calendars.persistence.CalendarRepository;
import dev.bti.smart_calendar.services.events.api.dto.EventDto;
import dev.bti.smart_calendar.services.events.api.dto.EventRequestDto;
import dev.bti.smart_calendar.services.events.constants.EventStatus;
import dev.bti.smart_calendar.services.events.event.CalendarItemEvent;
import dev.bti.smart_calendar.services.events.event.CalendarItemEventPublisher;
import dev.bti.smart_calendar.services.events.exceptions.EventException;
import dev.bti.smart_calendar.services.events.persistence.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final CalendarRepository calendarRepository;
    private final CalendarItemEventPublisher eventPublisher;

    private static final List<CalendarRole> WRITE_ROLES = List.of(CalendarRole.EDITOR, CalendarRole.MANAGER);
    private static final List<CalendarRole> READ_ROLES = List.of(CalendarRole.VIEWER, CalendarRole.EDITOR, CalendarRole.MANAGER);

    public Mono<EventDto> createEvent(String userId, String calendarId, EventRequestDto dto) {
        return verifyCalendarAccess(userId, calendarId, WRITE_ROLES)
                .flatMap(calendar -> {
                    EventEntity event = EventEntity.builder()
                            .calendarId(calendarId)
                            .title(dto.getTitle())
                            .description(dto.getDescription())
                            .location(dto.getLocation())
                            .status(dto.getStatus() != null ? dto.getStatus() : EventStatus.CONFIRMED)
                            .isAllDay(dto.isAllDay())
                            .startTime(dto.getStartTime())
                            .endTime(dto.getEndTime())
                            .timezone(dto.getTimezone())
                            .rrule(dto.getRrule())
                            .baseEventId(dto.getBaseEventId())
                            .recurrenceId(dto.getRecurrenceId())
                            .createdByUserId(userId)
                            .createdAt(Instant.now())
                            .updatedAt(Instant.now())
                            .build();

                    return eventRepository.save(event);
                })
                .flatMap(savedEvent -> publishEvent(savedEvent, userId, CalendarItemEvent.EventType.EVENT_CREATED)
                        .thenReturn(EventDto.fromEntity(savedEvent)));
    }

    public Mono<EventDto> createOverrideEvent(String userId, String calendarId, String baseEventId, Instant instanceTimeToOverride, EventRequestDto dto) {
        return verifyCalendarAccess(userId, calendarId, WRITE_ROLES)
                .flatMap(calendar -> eventRepository.findById(baseEventId))
                .switchIfEmpty(Mono.error(EventException.EVENT_NOT_FOUND()))
                .flatMap(baseEvent -> {
                    baseEvent.getExDates().add(instanceTimeToOverride);
                    baseEvent.setUpdatedAt(Instant.now());
                    return eventRepository.save(baseEvent).thenReturn(baseEvent);
                })
                .flatMap(baseEvent -> {
                    dto.setBaseEventId(baseEventId);
                    dto.setRecurrenceId(instanceTimeToOverride);
                    return createEvent(userId, calendarId, dto); 
                })
                .flatMap(overrideEvent -> eventPublisher.publish(CalendarItemEvent.builder()
                        .type(CalendarItemEvent.EventType.EVENT_OVERRIDDEN)
                        .eventId(baseEventId)
                        .calendarId(calendarId)
                        .userId(userId)
                        .build()
                ).thenReturn(overrideEvent));
    }

    public Flux<EventDto> getEventsInTimeframe(String userId, String calendarId, Instant start, Instant end) {
        return verifyCalendarAccess(userId, calendarId, READ_ROLES)
                .flatMapMany(calendar -> eventRepository.findByCalendarIdAndStartTimeBetween(calendarId, start, end))
                .map(EventDto::fromEntity);
    }

    public Mono<Void> deleteEvent(String userId, String calendarId, String eventId) {
        return verifyCalendarAccess(userId, calendarId, WRITE_ROLES)
                .flatMap(calendar -> eventRepository.findById(eventId))
                .switchIfEmpty(Mono.error(EventException.EVENT_NOT_FOUND()))
                .flatMap(event -> eventRepository.delete(event).thenReturn(event))
                .flatMap(deletedEvent -> publishEvent(deletedEvent, userId, CalendarItemEvent.EventType.EVENT_DELETED));
    }

    // --- Helpers ---

    private Mono<CalendarEntity> verifyCalendarAccess(String userId, String calendarId, List<CalendarRole> allowedRoles) {
        return calendarRepository.findById(calendarId)
                .switchIfEmpty(Mono.error(EventException.CALENDAR_NOT_FOUND()))
                .flatMap(calendar -> {
                    if (calendar.getOwnerId().equals(userId)) return Mono.just(calendar);
                    
                    CalendarRole role = calendar.getSharedWith().get(userId);
                    if (role != null && allowedRoles.contains(role)) {
                        return Mono.just(calendar);
                    }
                    return Mono.error(EventException.FORBIDDEN("You do not have permission to modify events in this calendar."));
                });
    }

    private Mono<Void> publishEvent(EventEntity event, String userId, CalendarItemEvent.EventType type) {
        return eventPublisher.publish(CalendarItemEvent.builder()
                .type(type)
                .eventId(event.getId())
                .calendarId(event.getCalendarId())
                .userId(userId)
                .build());
    }
}