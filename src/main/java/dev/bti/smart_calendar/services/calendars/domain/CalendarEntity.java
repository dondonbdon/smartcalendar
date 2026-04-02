package dev.bti.smart_calendar.services.calendars.domain;

import dev.bti.smart_calendar.services.calendars.constants.CalendarRole;
import dev.bti.smart_calendar.services.calendars.constants.CalendarSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "calendars")
public class CalendarEntity {

    @Id
    private String id;

    @Indexed
    private String ownerId;
    private String name;
    private String description;
    private String color;
    private String externalId;
    private String sourceUrl;

    private CalendarSource source;

    private boolean isReadOnly;
    private boolean isDefault;

    @Builder.Default
    private Map<String, DevicePreferences> devicePreferences = new ConcurrentHashMap<>();

    @Builder.Default
    private Map<String, CalendarRole> sharedWith = new ConcurrentHashMap<>();

    private Instant createdAt;
    private Instant updatedAt;

    public void putDevicePreference(String deviceId, DevicePreferences preferences) {
        this.devicePreferences.put(deviceId, preferences);
        this.updatedAt = Instant.now();
    }

    public void removeDevicePreference(String deviceId) {
        this.devicePreferences.remove(deviceId);
        this.updatedAt = Instant.now();
    }

}