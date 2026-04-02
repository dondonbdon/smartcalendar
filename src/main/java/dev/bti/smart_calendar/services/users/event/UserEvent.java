package dev.bti.smart_calendar.services.users.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {

    private EventType type;
    private String userId;
    private String username;
    private String email;
    private LocalDateTime timestamp;

    public enum EventType {
        USER_CREATED,
        USER_UPDATED,
        USER_DELETED
    }
}