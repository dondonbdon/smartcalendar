package dev.bti.smart_calendar.services.calendars.persistence;

import dev.bti.smart_calendar.services.calendars.domain.CalendarEntity;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface CalendarRepository extends ReactiveMongoRepository<CalendarEntity, String> {

    @Query("{ '$or': [ { 'ownerId': ?0 }, { 'sharedWith.?0': { '$exists': true } } ] }")
    Flux<CalendarEntity> findAllAccessibleCalendarsForUser(String userId);
}