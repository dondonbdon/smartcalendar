package dev.bti.smart_calendar.services.users.domain;

import dev.bti.smart_calendar.services.users.api.dto.UserDto;
import dev.bti.smart_calendar.services.users.api.dto.UserRequestDto;
import dev.bti.smart_calendar.services.users.event.UserEvent;
import dev.bti.smart_calendar.services.users.event.UserEventPublisher;
import dev.bti.smart_calendar.services.users.exceptions.UserException;
import dev.bti.smart_calendar.services.users.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserEventPublisher userEventPublisher;

    public Mono<UserDto> getUserById(String userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(UserException.USER_NOT_FOUND()))
                .map(UserDto::fromEntity);
    }

    public Mono<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(UserException.USER_NOT_FOUND()))
                .map(UserDto::fromEntity);
    }

    public Mono<UserDto> updateUser(String userId, UserRequestDto dto) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(UserException.USER_NOT_FOUND()))
                .flatMap(user -> {
                    if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
                    if (dto.getLastName() != null) user.setLastName(dto.getLastName());
                    if (dto.getPhoneNumber() != null) user.setPhoneNumber(dto.getPhoneNumber());
                    if (dto.getAvatarUrl() != null) user.setAvatarUrl(dto.getAvatarUrl());
                    if (dto.getPreferredLanguage() != null) user.setPreferredLanguage(dto.getPreferredLanguage());
                    if (dto.getPreferredCurrency() != null) user.setPreferredCurrency(dto.getPreferredCurrency());
                    
                    user.setReceiveNotifications(dto.isReceiveNotifications());

                    if (dto.getAddress() != null) {
                        user.setAddress(UserEntity.Address.builder()
                                .street(dto.getAddress().getStreet())
                                .city(dto.getAddress().getCity())
                                .state(dto.getAddress().getState())
                                .postalCode(dto.getAddress().getPostalCode())
                                .country(dto.getAddress().getCountry())
                                .build());
                    }

                    user.setUpdatedAt(Instant.now());

                    return userRepository.save(user);
                })
                .flatMap(savedUser -> {
                    UserEvent event = UserEvent.builder()
                            .type(UserEvent.EventType.USER_UPDATED)
                            .userId(savedUser.getId())
                            .username(savedUser.getUsername())
                            .email(savedUser.getEmail())
                            .build();

                    return userEventPublisher.publish(event)
                            .thenReturn(UserDto.fromEntity(savedUser));
                });
    }

    public Mono<Void> deleteUser(String userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(UserException.USER_NOT_FOUND()))
                .flatMap(user -> {
                    user.setActive(false);
                    user.setUpdatedAt(Instant.now());
                    return userRepository.save(user);
                })
                .flatMap(savedUser -> {
                    UserEvent event = UserEvent.builder()
                            .type(UserEvent.EventType.USER_DELETED)
                            .userId(savedUser.getId())
                            .username(savedUser.getUsername())
                            .email(savedUser.getEmail())
                            .build();

                    return userEventPublisher.publish(event);
                });
    }
}