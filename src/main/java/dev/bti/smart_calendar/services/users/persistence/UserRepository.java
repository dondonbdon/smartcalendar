package dev.bti.smart_calendar.services.users.persistence;

import dev.bti.smart_calendar.services.users.domain.UserEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveMongoRepository<UserEntity, String> {
    Mono<UserEntity> findByEmail(String email);
    Mono<UserEntity> findByUsername(String username);
    Mono<UserEntity> findByPhoneNumber(String phoneNumber);
    Mono<UserEntity> findBySessionRefreshToken(String refreshToken);
}
