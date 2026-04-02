package dev.bti.smart_calendar.services.sync.persistence;

import dev.bti.smart_calendar.services.sync.constants.SyncStatus;
import dev.bti.smart_calendar.services.sync.domain.SyncJobEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface SyncJobRepository extends ReactiveMongoRepository<SyncJobEntity, String> {

    Flux<SyncJobEntity> findAllByStatus(SyncStatus status);
}