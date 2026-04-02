package dev.bti.smart_calendar.services.auth.api.dto;

import dev.bti.smart_calendar.services.users.domain.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthDto {
    private String accessToken;
    private String refreshToken;
    private String userId;
    private String username;
    private String avatarUrl;

    public static AuthDto currentFromUserEntity(String deviceUuid, UserEntity userEntity) {
        return AuthDto.builder()
                .accessToken(userEntity.getSessions().get(deviceUuid).getAccessToken())
                .refreshToken(userEntity.getSessions().get(deviceUuid).getRefreshToken())
                .userId(userEntity.getId())
                .username(userEntity.getUsername())
                .avatarUrl(userEntity.getAvatarUrl())
                .build();
    }
}