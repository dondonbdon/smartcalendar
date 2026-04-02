package dev.bti.smart_calendar.services.auth.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthEvent {

    private EventType type;
    private String userId;
    private String username;
    private String deviceId;
    private LocalDateTime timestamp;
    private String ipAddress;
    private String userAgent;

    public enum EventType {
        USER_LOGGED_IN,
        USER_LOGGED_OUT,
        TOKEN_REFRESHED,
        SESSION_INVALIDATED
    }
}