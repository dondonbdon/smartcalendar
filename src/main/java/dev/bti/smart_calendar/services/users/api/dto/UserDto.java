package dev.bti.smart_calendar.services.users.api.dto;

import dev.bti.smart_calendar.services.users.domain.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private String id;
    private String username;
    private String email;

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String avatarUrl;

    private AddressDto address;

    private boolean receiveNotifications;
    private String preferredLanguage;
    private String preferredCurrency;

    private List<String> roles;
    private boolean isActive;
    private boolean isVerified;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastLogin;

    /**
     * Maps UserEntity to UserDto
     */
    public static UserDto fromEntity(UserEntity entity) {
        return UserDto.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .phoneNumber(entity.getPhoneNumber())
                .avatarUrl(entity.getAvatarUrl())
                .address(entity.getAddress() != null ? AddressDto.builder()
                        .street(entity.getAddress().getStreet())
                        .city(entity.getAddress().getCity())
                        .state(entity.getAddress().getState())
                        .postalCode(entity.getAddress().getPostalCode())
                        .country(entity.getAddress().getCountry())
                        .build() : null)
                .receiveNotifications(entity.isReceiveNotifications())
                .preferredLanguage(entity.getPreferredLanguage())
                .preferredCurrency(entity.getPreferredCurrency())
                .roles(entity.getRoles())
                .isActive(entity.isActive())
                .isVerified(entity.isVerified())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .lastLogin(entity.getLastLogin())
                .build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressDto {
        private String street;
        private String city;
        private String state;
        private String postalCode;
        private String country;
    }
}