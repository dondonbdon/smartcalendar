package dev.bti.smart_calendar.services.events.api.dto;

import dev.bti.smart_calendar.services.events.domain.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/calendars/{calendarId}/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<EventDto> createEvent(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId,
            @RequestBody EventRequestDto request) {
        return eventService.createEvent(userId, calendarId, request);
    }

    @PostMapping("/{baseEventId}/override")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<EventDto> createOverride(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId,
            @PathVariable String baseEventId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant instanceTime,
            @RequestBody EventRequestDto request) {
        return eventService.createOverrideEvent(userId, calendarId, baseEventId, instanceTime, request);
    }

    @GetMapping
    public Flux<EventDto> getEvents(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        return eventService.getEventsInTimeframe(userId, calendarId, start, end);
    }

    @DeleteMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteEvent(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId,
            @PathVariable String eventId) {
        return eventService.deleteEvent(userId, calendarId, eventId);
    }
}