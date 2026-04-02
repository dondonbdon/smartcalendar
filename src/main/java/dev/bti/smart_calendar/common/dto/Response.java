package dev.bti.smart_calendar.common.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class Response {
    Boolean success;
    String message;
}
