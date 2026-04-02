package dev.bti.smart_calendar.services.auth.domain;

import dev.bti.smart_calendar.services.auth.api.dto.AuthDto;
import dev.bti.smart_calendar.services.auth.api.dto.LoginRequestDto;
import dev.bti.smart_calendar.services.auth.exceptions.AuthenticationException;
import dev.bti.smart_calendar.services.auth.exceptions.AuthenticationValidationException;
import dev.bti.smart_calendar.common.dto.Credential;
import dev.bti.smart_calendar.common.domain.JwtService;
import dev.bti.smart_calendar.services.users.api.dto.UserRequestDto;
import dev.bti.smart_calendar.services.users.domain.UserEntity;
import dev.bti.smart_calendar.services.users.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public Mono<AuthDto> createUser(UserRequestDto userRequestDto) {
        return userRepository.findByEmail(userRequestDto.getEmail())
                .flatMap(_ -> Mono.<UserEntity>error(
                        new AuthenticationValidationException("EMAIL_IN_USE", "Email already in use")
                ))
                .switchIfEmpty(Mono.defer(() -> {
                    UserEntity user = UserEntity.builder()
                            .id(UUID.randomUUID().toString())
                            .email(userRequestDto.getEmail())
                            .username(userRequestDto.getUsername())
                            .phoneNumber(userRequestDto.getPhoneNumber())
                            .avatarUrl(userRequestDto.getAvatarUrl())
                            .createdAt(Instant.now())
                            .build();

                    return userRepository.save(user);
                }))
                .flatMap(user -> {
                    String deviceId = userRequestDto.getDeviceId() == null || userRequestDto.getDeviceId().isBlank()
                            ? UUID.randomUUID().toString()
                            : userRequestDto.getDeviceId();

                    return createSessionAndSaveUser(user, deviceId);
                });
    }

    public Mono<AuthDto> loginUser(LoginRequestDto request) {
        if (request.getCredentialType() == null) {
            request.setCredentialType(Credential.of(request.getCredential()).getCredentialType());
        }

        Mono<UserEntity> userMono = switch (request.getCredentialType()) {
            case EMAIL -> userRepository.findByEmail(request.getCredential());
            case PHONE -> userRepository.findByPhoneNumber(request.getCredential());
            case USERNAME -> userRepository.findByUsername(request.getCredential());
            case UID -> userRepository.findById(request.getCredential());
        };

        return userMono
                .switchIfEmpty(Mono.error(AuthenticationException.INVALID_CREDENTIALS()))
                .flatMap(user -> {
                    String deviceId = request.getDeviceId() == null || request.getDeviceId().isBlank()
                            ? UUID.randomUUID().toString()
                            : request.getDeviceId();

                    return createSessionAndSaveUser(user, deviceId);
                });
    }

    public Mono<AuthDto> refresh(String refreshToken, String deviceId) {

        return userRepository.findBySessionRefreshToken(refreshToken)
                .switchIfEmpty(Mono.error(AuthenticationException.TOKEN_INVALID()))
                .flatMap(user -> {
                    UserEntity.UserSession session = user.getSessions().get(deviceId);

                    if (session == null || !refreshToken.equals(session.getRefreshToken())) {
                        return Mono.error(new AuthenticationException(
                                "SESSION_INVALID",
                                "Session invalid or device mismatch",
                                HttpStatus.UNAUTHORIZED
                        ));
                    }

                    if (session.getExpiresAt() != null && LocalDateTime.now().isAfter(session.getExpiresAt())) {
                        return Mono.error(AuthenticationException.TOKEN_EXPIRED());
                    }

                    String newAccessToken = jwtService.createAccessToken(user.getId(), deviceId);
                    String newRefreshToken = jwtService.createRefreshToken();

                    session.setAccessToken(newAccessToken);
                    session.setRefreshToken(newRefreshToken);
                    session.setExpiresAt(LocalDateTime.now().plusDays(30));

                    return userRepository.save(user)
                            .map(u -> AuthDto.builder()
                                    .accessToken(newAccessToken)
                                    .refreshToken(newRefreshToken)
                                    .userId(u.getId())
                                    .username(u.getUsername())
                                    .avatarUrl(u.getAvatarUrl())
                                    .build());
                });
    }

    public Mono<Void> logout(String token, String deviceId) {
        String cleanToken = stripBearer(token);

        if (!jwtService.isTokenValid(cleanToken)) {
            return Mono.error(AuthenticationException.TOKEN_INVALID());
        }

        String userId = jwtService.extractUserId(cleanToken);

        return userRepository.findById(userId)
                .flatMap(user -> {
                    user.getSessions().remove(deviceId);
                    return userRepository.save(user);
                })
                .then();
    }

    // ========================
    // INTERNAL HELPERS
    // ========================

    private Mono<AuthDto> createSessionAndSaveUser(UserEntity user, String deviceId) {
        String accessToken = jwtService.createAccessToken(user.getId(), deviceId);
        String refreshToken = jwtService.createRefreshToken();

        UserEntity.UserSession session = UserEntity.UserSession.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .loginAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();

        user.onLogin(deviceId, session);

        return userRepository.save(user)
                .map(savedUser -> AuthDto.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .userId(savedUser.getId())
                        .username(savedUser.getUsername())
                        .avatarUrl(savedUser.getAvatarUrl())
                        .build()
                );
    }

    private String stripBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return token;
    }
}