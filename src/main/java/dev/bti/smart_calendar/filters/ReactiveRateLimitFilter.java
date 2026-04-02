package dev.bti.smart_calendar.filters;

import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(-80)
public class ReactiveRateLimitFilter implements WebFilter {

    private final ConcurrentHashMap<String, WindowCounter> requestCounts = new ConcurrentHashMap<>();

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String ip = getClientIP(exchange);
        String path = exchange.getRequest().getURI().getPath();

        long windowSize = 60_000;
        int maxRequests = path.startsWith("/api/v1/forms/public") ? 5 : 60;
        
        long currentWindow = Instant.now().toEpochMilli() / windowSize;
        String key = ip + ":" + path;

        WindowCounter counter = requestCounts.compute(key, (k, v) -> {
            if (v == null || v.window() != currentWindow) {
                return new WindowCounter(currentWindow, 1);
            }
            return new WindowCounter(currentWindow, v.count() + 1);
        });

        if (counter.count() > maxRequests) {
            return rejectRequest(exchange);
        }

        return chain.filter(exchange);
    }

    private Mono<Void> rejectRequest(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        
        byte[] bytes = "Too many requests - please slow down.".getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private String getClientIP(ServerWebExchange exchange) {
        String xfHeader = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isBlank()) {
            return xfHeader.split(",")[0].trim();
        }
        
        if (exchange.getRequest().getRemoteAddress() != null) {
            return exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        }
        
        return "unknown-ip";
    }


    private record WindowCounter(long window, int count) {}
}