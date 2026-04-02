package dev.bti.smart_calendar.services.users.domain;

import dev.bti.smart_calendar.services.users.api.dto.UserRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class UserEntity {

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String avatarUrl;

    private Address address;

    private boolean receiveNotifications;
    private String preferredLanguage;
    private String preferredCurrency;

    private List<String> roles;
    private boolean isActive;
    private boolean isVerified;

    @Builder.Default
    private ConcurrentMap<String, UserSession> sessions = new ConcurrentHashMap<>();

    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastLogin;

    // -------------------
    // Factory methods
    // -------------------

    /**
     * Create a normal user from request DTO
     */
    public static UserEntity fromRequestDto(UserRequestDto dto) {
        return UserEntity.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .phoneNumber(dto.getPhoneNumber())
                .avatarUrl(dto.getAvatarUrl())
                .address(Address.builder()
                        .street(dto.getAddress() != null ? dto.getAddress().getStreet() : null)
                        .city(dto.getAddress() != null ? dto.getAddress().getCity() : null)
                        .state(dto.getAddress() != null ? dto.getAddress().getState() : null)
                        .postalCode(dto.getAddress() != null ? dto.getAddress().getPostalCode() : null)
                        .country(dto.getAddress() != null ? dto.getAddress().getCountry() : null)
                        .build())
                .receiveNotifications(dto.isReceiveNotifications())
                .preferredLanguage(dto.getPreferredLanguage())
                .preferredCurrency(dto.getPreferredCurrency())
                .roles(List.of("ROLE_USER"))
                .isActive(true)
                .isVerified(false)
                .createdAt(Instant.now())
                .build();
    }

    /**
     * Create an admin user from request DTO
     */
    public static UserEntity fromRequestDtoAdmin(UserRequestDto dto) {
        UserEntity user = fromRequestDto(dto);
        user.setRoles(List.of("ROLE_ADMIN"));
        return user;
    }

    public void onLogin(String deviceUuid, UserSession userSession) {
        this.lastLogin = Instant.now();
        this.sessions.put(deviceUuid, userSession);
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Address {
        private String street;
        private String city;
        private String state;
        private String postalCode;
        private String country;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserSession {
        private String accessToken;
        private String refreshToken;
        private LocalDateTime loginAt;
        private LocalDateTime expiresAt;
    }
}