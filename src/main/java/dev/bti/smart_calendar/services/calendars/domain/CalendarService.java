package dev.bti.smart_calendar.services.calendars.domain;

import dev.bti.smart_calendar.services.calendars.api.dto.CalendarDto;
import dev.bti.smart_calendar.services.calendars.api.dto.CalendarRequestDto;
import dev.bti.smart_calendar.services.calendars.constants.CalendarRole;
import dev.bti.smart_calendar.services.calendars.constants.CalendarSource;
import dev.bti.smart_calendar.services.calendars.event.CalendarEvent;
import dev.bti.smart_calendar.services.calendars.event.CalendarEventPublisher;
import dev.bti.smart_calendar.services.calendars.exceptions.CalendarException;
import dev.bti.smart_calendar.services.calendars.persistence.CalendarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalendarService {

    private final CalendarRepository repository;
    private final ReactiveMongoTemplate mongoTemplate;
    private final CalendarEventPublisher eventPublisher;

    public Mono<CalendarDto> createCalendar(String ownerId, CalendarRequestDto dto) {
        CalendarEntity calendar = CalendarEntity.builder()
                .ownerId(ownerId)
                .name(dto.getName())
                .description(dto.getDescription())
                .color(dto.getColor())
                .isDefault(dto.isDefault())
                .source(dto.getSource() != null ? dto.getSource() : CalendarSource.LOCAL)
                .externalId(dto.getExternalId())
                .sourceUrl(dto.getSourceUrl())
                .isReadOnly(dto.isReadOnly())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        return repository.save(calendar)
                .flatMap(saved -> publishEvent(saved, CalendarEvent.EventType.CALENDAR_CREATED)
                        .thenReturn(CalendarDto.fromEntity(saved)));
    }

    public Flux<CalendarDto> getUserCalendars(String userId) {
        return repository.findAllAccessibleCalendarsForUser(userId)
                .map(CalendarDto::fromEntity);
    }

    public Mono<CalendarDto> getCalendarById(String calendarId, String userId) {
        return repository.findById(calendarId)
                .switchIfEmpty(Mono.error(CalendarException.NOT_FOUND()))
                .flatMap(cal -> checkAccess(cal, userId, List.of(CalendarRole.VIEWER, CalendarRole.EDITOR, CalendarRole.MANAGER)))
                .map(CalendarDto::fromEntity);
    }

    public Mono<CalendarDto> updateCalendar(String calendarId, String userId, CalendarRequestDto dto) {
        return repository.findById(calendarId)
                .switchIfEmpty(Mono.error(CalendarException.NOT_FOUND()))
                .flatMap(cal -> checkAccess(cal, userId, List.of(CalendarRole.MANAGER)))
                .flatMap(cal -> {
                    if (dto.getName() != null) cal.setName(dto.getName());
                    if (dto.getDescription() != null) cal.setDescription(dto.getDescription());
                    if (dto.getColor() != null) cal.setColor(dto.getColor());
                    cal.setUpdatedAt(Instant.now());
                    return repository.save(cal);
                })
                .flatMap(saved -> publishEvent(saved, CalendarEvent.EventType.CALENDAR_UPDATED)
                        .thenReturn(CalendarDto.fromEntity(saved)));
    }

    public Mono<Void> deleteCalendar(String calendarId, String userId) {
        return repository.findById(calendarId)
                .switchIfEmpty(Mono.error(CalendarException.NOT_FOUND()))
                .flatMap(cal -> {
                    if (!cal.getOwnerId().equals(userId)) {
                        return Mono.error(CalendarException.FORBIDDEN("Only the owner can delete this calendar"));
                    }
                    return repository.delete(cal).thenReturn(cal);
                })
                .flatMap(deleted -> publishEvent(deleted, CalendarEvent.EventType.CALENDAR_DELETED));
    }

    // --- Partial Updates (Sharing & Preferences) ---

    public Mono<Void> shareCalendar(String calendarId, String requestingUserId, String targetUserId, CalendarRole role) {
        return repository.findById(calendarId)
                .switchIfEmpty(Mono.error(CalendarException.NOT_FOUND()))
                .flatMap(cal -> checkAccess(cal, requestingUserId, List.of(CalendarRole.MANAGER)))
                .flatMap(cal -> {
                    Query query = new Query(Criteria.where("_id").is(calendarId));
                    Update update = new Update()
                            .set("sharedWith." + targetUserId, role)
                            .set("updatedAt", Instant.now());
                    return mongoTemplate.updateFirst(query, update, CalendarEntity.class).thenReturn(cal);
                })
                .flatMap(cal -> publishShareEvent(cal, targetUserId, CalendarEvent.EventType.CALENDAR_SHARED));
    }

    public Mono<Void> updateDevicePreferences(String calendarId, String userId, String deviceId, DevicePreferences prefs) {
        return repository.findById(calendarId)
                .switchIfEmpty(Mono.error(CalendarException.NOT_FOUND()))
                // Only require that they have AT LEAST viewer access to set preferences
                .flatMap(cal -> checkAccess(cal, userId, List.of(CalendarRole.VIEWER, CalendarRole.EDITOR, CalendarRole.MANAGER)))
                .flatMap(cal -> {
                    Query query = new Query(Criteria.where("_id").is(calendarId));
                    Update update = new Update()
                            .set("devicePreferences." + deviceId, prefs)
                            .set("updatedAt", Instant.now());
                    return mongoTemplate.updateFirst(query, update, CalendarEntity.class).then();
                });
    }

    // --- Security Helpers ---

    private Mono<CalendarEntity> checkAccess(CalendarEntity calendar, String userId, List<CalendarRole> allowedRoles) {
        if (calendar.getOwnerId().equals(userId)) return Mono.just(calendar);
        
        CalendarRole userRole = calendar.getSharedWith().get(userId);
        if (userRole != null && allowedRoles.contains(userRole)) {
            return Mono.just(calendar);
        }
        return Mono.error(CalendarException.FORBIDDEN("You do not have permission to perform this action."));
    }

    private Mono<Void> publishEvent(CalendarEntity calendar, CalendarEvent.EventType type) {
        return eventPublisher.publish(CalendarEvent.builder()
                .type(type)
                .calendarId(calendar.getId())
                .ownerId(calendar.getOwnerId())
                .build());
    }

    private Mono<Void> publishShareEvent(CalendarEntity calendar, String targetUserId, CalendarEvent.EventType type) {
        return eventPublisher.publish(CalendarEvent.builder()
                .type(type)
                .calendarId(calendar.getId())
                .ownerId(calendar.getOwnerId())
                .targetUserId(targetUserId)
                .build());
    }
}