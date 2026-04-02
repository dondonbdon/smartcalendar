package dev.bti.smart_calendar.filters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.bti.smart_calendar.common.dto.SuccessResponse;
import dev.bti.smart_calendar.common.util.RouteMatcher;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.result.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
@Order(-40)
public class RouteExistenceFilter implements WebFilter {

    private final RequestMappingHandlerMapping handlerMapping;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private RouteMatcher routeMatcher;

    public RouteExistenceFilter(@Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }
    @PostConstruct
    protected void init() {
        var requestMappings = handlerMapping.getHandlerMethods();
        Set<String> endpoints = new HashSet<>();
        
        requestMappings.forEach((requestMappingInfo, _) -> requestMappingInfo.getPatternsCondition().getPatterns().forEach(pattern ->
                endpoints.add(pattern.getPatternString())
        ));

        log.info("Found {} endpoints", Arrays.toString(endpoints.toArray()));
        this.routeMatcher = new RouteMatcher(endpoints);
    }

    @Override
    @NonNull
    public Mono<Void> filter(ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (path.startsWith("/ws") || path.startsWith("/actuator")) {
            return chain.filter(exchange);
        }

        if (routeMatcher.isMatch(path)) {
            return chain.filter(exchange);
        } else {
            return routeNotFound(exchange);
        }
    }

    private Mono<Void> routeNotFound(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.NOT_FOUND);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        SuccessResponse<?> res = SuccessResponse.builder()
                .message("Route not found.")
                .success(false)
                .payload(routeMatcher.getRoutes())
                .build();

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(res);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            byte[] bytes = "{\"success\":false,\"message\":\"Route not found.\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }
}