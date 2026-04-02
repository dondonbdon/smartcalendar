package dev.bti.smart_calendar.services.sync.integration;

import dev.bti.smart_calendar.services.sync.exceptions.SyncException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class IcsClient {

    private final WebClient webClient;

    /**
     * Fetches the raw text content of an ICS file from a remote URL.
     */
    public Mono<String> fetchIcsContent(String url) {
        if (url == null || url.isBlank()) {
            return Mono.error(SyncException.INVALID_SYNC_DATA("Source URL is missing or empty."));
        }

        log.debug("Fetching ICS content from URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(error -> {
                    log.error("Failed to fetch ICS from {}", url, error);
                    return Mono.error(SyncException.EXTERNAL_SERVICE_UNAVAILABLE("ICS Provider"));
                });
    }
}