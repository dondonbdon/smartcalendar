package dev.bti.smart_calendar.services.calendars.api.dto;

import dev.bti.smart_calendar.services.calendars.constants.CalendarRole;
import dev.bti.smart_calendar.services.calendars.domain.CalendarEntity;
import dev.bti.smart_calendar.services.calendars.domain.DevicePreferences;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
public class CalendarDto {
    private String id;
    private String ownerId;
    private String name;
    private String description;
    private String color;
    private boolean isDefault;
    private boolean isReadOnly;
    private Instant createdAt;
    private Instant updatedAt;
    
    // We expose roles so the UI knows what the current user is allowed to do
    private Map<String, CalendarRole> sharedWith;
    private Map<String, DevicePreferences> devicePreferences;

    public static CalendarDto fromEntity(CalendarEntity entity) {
        return CalendarDto.builder()
                .id(entity.getId())
                .ownerId(entity.getOwnerId())
                .name(entity.getName())
                .description(entity.getDescription())
                .color(entity.getColor())
                .isDefault(entity.isDefault())
                .isReadOnly(entity.isReadOnly())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .sharedWith(entity.getSharedWith())
                .devicePreferences(entity.getDevicePreferences())
                .build();
    }
}