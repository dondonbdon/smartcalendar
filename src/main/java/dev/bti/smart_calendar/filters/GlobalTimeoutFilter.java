package dev.bti.smart_calendar.filters;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Component
public class GlobalTimeoutFilter implements WebFilter {

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, WebFilterChain chain) {
        return chain.filter(exchange)
                .timeout(Duration.ofSeconds(15))
                .onErrorResume(TimeoutException.class, e -> {
                    exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.GATEWAY_TIMEOUT); // 504 Error
                    return exchange.getResponse().setComplete();
                });
    }
}