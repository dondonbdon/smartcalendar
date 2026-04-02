package dev.bti.smart_calendar.filters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.bti.smart_calendar.common.dto.ErrorResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
@Order(-70)
public class ContentTypeValidationFilter implements WebFilter {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    @NonNull
    public Mono<Void> filter(ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        HttpMethod method = exchange.getRequest().getMethod();
        String path = exchange.getRequest().getURI().getPath();

        if (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.PATCH) {

            if (path.startsWith("/api/v1/files/upload")) {
                return chain.filter(exchange);
            }

            MediaType contentType = exchange.getRequest().getHeaders().getContentType();

            if (contentType == null || !contentType.isCompatibleWith(MediaType.APPLICATION_JSON)) {
                return rejectRequest(exchange);
            }
        }

        return chain.filter(exchange);
    }

    private Mono<Void> rejectRequest(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();

        response.setStatusCode(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            ErrorResponse errorResponse = ErrorResponse.builder()
                    .success(false)
                    .message("Unsupported Media Type. Please send requests as application/json.")
                    .build();

            byte[] bytes = mapper.writeValueAsBytes(errorResponse);

            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));

        } catch (JsonProcessingException e) {
            byte[] bytes = "{\"success\":false,\"message\":\"Unsupported Media Type\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        }
    }
}