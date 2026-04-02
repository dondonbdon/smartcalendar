package dev.bti.smart_calendar.services.sync.event;

import dev.bti.smart_calendar.services.sync.domain.SyncProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class SyncCommandListener {

    private final ObjectMapper objectMapper;
    private final SyncProcessorService syncProcessorService;

    @KafkaListener(topics = SyncCommandPublisher.SYNC_COMMANDS_TOPIC, groupId = "sync-workers-group")
    public void handleSyncCommand(String json) {
        try {
            SyncCommandEvent command = objectMapper.readValue(json, SyncCommandEvent.class);
            log.info("Received SyncCommand for calendar {} triggered by user {}", command.getCalendarId(), command.getUserId());

            syncProcessorService.executeSync(command)
                    .doOnSuccess(v -> log.info("Successfully completed sync for calendar {}", command.getCalendarId()))
                    .doOnError(e -> log.error("Sync failed for calendar {}", command.getCalendarId(), e))
                    .subscribe();
                    
        } catch (Exception e) {
            log.error("Failed to deserialize or process SyncCommand JSON: {}", json, e);
        }
    }
}