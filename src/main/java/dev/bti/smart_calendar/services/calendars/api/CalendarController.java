package dev.bti.smart_calendar.services.calendars.api;

import dev.bti.smart_calendar.common.dto.SuccessResponse;
import dev.bti.smart_calendar.services.calendars.api.dto.CalendarDto;
import dev.bti.smart_calendar.services.calendars.api.dto.CalendarRequestDto;
import dev.bti.smart_calendar.services.calendars.constants.CalendarRole;
import dev.bti.smart_calendar.services.calendars.domain.CalendarService;
import dev.bti.smart_calendar.services.calendars.domain.DevicePreferences;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/calendars")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarService calendarService;

    @PostMapping
    public Mono<ResponseEntity<SuccessResponse<?>>> createCalendar(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody CalendarRequestDto request) {
        return calendarService.createCalendar(userId, request)
                .map(calendar -> ResponseEntity.status(HttpStatus.CREATED).body(
                        SuccessResponse.<CalendarDto>builder()
                                .success(true)
                                .message("Calendar created successfully")
                                .payload(calendar)
                                .build()
                ));
    }

    @GetMapping
    public Mono<ResponseEntity<SuccessResponse<?>>> getMyCalendars(@RequestHeader("X-User-Id") String userId) {
        return calendarService.getUserCalendars(userId)
                .collectList() // Transform the Flux into a Mono<List<CalendarDto>>
                .map(calendars -> ResponseEntity.ok(
                        SuccessResponse.<List<CalendarDto>>builder()
                                .success(true)
                                .message("Calendars retrieved successfully")
                                .payload(calendars)
                                .build()
                ));
    }

    @GetMapping("/{calendarId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> getCalendar(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId) {
        return calendarService.getCalendarById(calendarId, userId)
                .map(calendar -> ResponseEntity.ok(
                        SuccessResponse.<CalendarDto>builder()
                                .success(true)
                                .message("Calendar retrieved successfully")
                                .payload(calendar)
                                .build()
                ));
    }

    @PutMapping("/{calendarId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> updateCalendar(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId,
            @RequestBody CalendarRequestDto request) {
        return calendarService.updateCalendar(calendarId, userId, request)
                .map(calendar -> ResponseEntity.ok(
                        SuccessResponse.<CalendarDto>builder()
                                .success(true)
                                .message("Calendar updated successfully")
                                .payload(calendar)
                                .build()
                ));
    }

    @DeleteMapping("/{calendarId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> deleteCalendar(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId) {
        return calendarService.deleteCalendar(calendarId, userId)
                .then(Mono.just(ResponseEntity.ok(
                        SuccessResponse.<Void>builder()
                                .success(true)
                                .message("Calendar deleted successfully")
                                .build()
                )));
    }

    // --- Sub-resource endpoints ---

    @PutMapping("/{calendarId}/share/{targetUserId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> shareCalendar(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId,
            @PathVariable String targetUserId,
            @RequestParam CalendarRole role) {
        return calendarService.shareCalendar(calendarId, userId, targetUserId, role)
                .then(Mono.just(ResponseEntity.ok(
                        SuccessResponse.<Void>builder()
                                .success(true)
                                .message("Calendar shared successfully")
                                .build()
                )));
    }

    @PutMapping("/{calendarId}/preferences/{deviceId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> updatePreferences(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String calendarId,
            @PathVariable String deviceId,
            @RequestBody DevicePreferences preferences) {
        return calendarService.updateDevicePreferences(calendarId, userId, deviceId, preferences)
                .then(Mono.just(ResponseEntity.ok(
                        SuccessResponse.<Void>builder()
                                .success(true)
                                .message("Calendar preferences updated successfully")
                                .build()
                )));
    }
}