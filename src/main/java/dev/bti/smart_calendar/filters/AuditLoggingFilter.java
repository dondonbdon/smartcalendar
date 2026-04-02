package dev.bti.smart_calendar.filters;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class AuditLoggingFilter implements WebFilter {

    @Override
    @NonNull
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        long startTime = System.currentTimeMillis();
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();

        return chain.filter(exchange)
                .doFinally(_ -> {
                    long executionTime = System.currentTimeMillis() - startTime;
                    int statusCode = exchange.getResponse().getStatusCode() != null ?
                            exchange.getResponse().getStatusCode().value() : 500;

                    if (statusCode >= 400) {
                        log.warn("API Failed: {} {} - Status: {} - Time: {}ms",
                                method, path, statusCode, executionTime);
                    } else {
                        log.info("API Success: {} {} - Status: {} - Time: {}ms",
                                method, path, statusCode, executionTime);
                    }
                });
    }
}