package dev.bti.smart_calendar.services.events.persistence;

import dev.bti.smart_calendar.services.events.domain.EventEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import java.time.Instant;

@Repository
public interface EventRepository extends ReactiveMongoRepository<EventEntity, String> {

    Flux<EventEntity> findByCalendarIdAndStartTimeBetween(String calendarId, Instant start, Instant end);
    Flux<EventEntity> findAllByBaseEventId(String baseEventId);
    Flux<EventEntity> findAllByCalendarId(String calendarId);
}