package dev.bti.smart_calendar.services.calendars.api.dto;

import dev.bti.smart_calendar.services.calendars.constants.CalendarSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarRequestDto {
    private String name;
    private String description;
    private String color;
    private boolean isDefault;
    private CalendarSource source;
    private String externalId;
    private String sourceUrl;
    private boolean isReadOnly;
}