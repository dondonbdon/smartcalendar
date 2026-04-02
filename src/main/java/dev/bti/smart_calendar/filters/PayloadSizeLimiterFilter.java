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

@Component
@Order(-100)
public class PayloadSizeLimiterFilter implements WebFilter {

    private static final long MAX_PAYLOAD_SIZE_BYTES = 2 * 1024 * 1024;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    @NonNull
    public Mono<Void> filter(ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        HttpMethod method = exchange.getRequest().getMethod();

        if (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.PATCH) {
            if (exchange.getRequest().getURI().getPath().startsWith("/api/v1/files/upload")) {
                return chain.filter(exchange);
            }

            long contentLength = exchange.getRequest().getHeaders().getContentLength();

            if (contentLength > MAX_PAYLOAD_SIZE_BYTES) {
                return rejectRequest(exchange);
            }

        }

        return chain.filter(exchange);
    }

    private Mono<Void> rejectRequest(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.CONTENT_TOO_LARGE);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            SuccessResponse<?> res = SuccessResponse.builder()
                    .success(false)
                    .message("Payload Too Large. Maximum allowed size is 2MB.")
                    .build();
                    
            byte[] bytes = mapper.writeValueAsBytes(res);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            byte[] bytes = "{\"success\":false,\"message\":\"Payload Too Large\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }
}