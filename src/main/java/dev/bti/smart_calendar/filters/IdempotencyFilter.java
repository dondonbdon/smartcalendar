package dev.bti.smart_calendar.filters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.bti.smart_calendar.common.dto.SuccessResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(-60)

public class IdempotencyFilter implements WebFilter {

    private static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";
    private static final long LOCK_DURATION_MS = 10_000;

    private final Map<String, Long> activeRequests = new ConcurrentHashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    @NonNull
    public Mono<Void> filter(ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        HttpMethod method = exchange.getRequest().getMethod();

        if (method != HttpMethod.POST && method != HttpMethod.PATCH) {
            return chain.filter(exchange);
        }

        String idempotencyKey = exchange.getRequest().getHeaders().getFirst(IDEMPOTENCY_KEY_HEADER);

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return chain.filter(exchange);
        }

        long now = System.currentTimeMillis();

        if (Math.random() < 0.1) {
            activeRequests.entrySet().removeIf(entry -> entry.getValue() < now);
        }

        Long existingExpiration = activeRequests.putIfAbsent(idempotencyKey, now + LOCK_DURATION_MS);

        if (existingExpiration != null && existingExpiration > now) {
            return rejectDuplicate(exchange);
        }

        return chain.filter(exchange);
    }

    private Mono<Void> rejectDuplicate(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.CONFLICT); // 409 Conflict
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            SuccessResponse<?> res = SuccessResponse.builder()
                    .success(false)
                    .message("Duplicate request detected. Please wait a moment.")
                    .build();

            byte[] bytes = mapper.writeValueAsBytes(res);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            byte[] bytes = "{\"success\":false,\"message\":\"Duplicate request\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }
}