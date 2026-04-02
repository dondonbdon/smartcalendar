package dev.bti.smart_calendar.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Component
public class PublicPathProvider {

    private static final List<String> BASE_PUBLIC_PATHS = List.of(
            "/**"
    );

    private final boolean devMode;

    public PublicPathProvider(@Value("${app.dev-mode:false}") boolean devMode) {
        log.info("HELLO");
        this.devMode = devMode;

        log.info(String.valueOf(devMode));
    }

    public List<String> getPublicPaths() {
        if (devMode) {
            return Stream.concat(BASE_PUBLIC_PATHS.stream(),
                            Stream.of("/api/v1/admin/**", "/api/v1/media/**"))
                    .toList();
        }

        log.info(BASE_PUBLIC_PATHS.toString());
        return BASE_PUBLIC_PATHS;
    }
}