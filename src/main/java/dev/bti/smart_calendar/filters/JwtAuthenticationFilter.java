package dev.bti.smart_calendar.filters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.bti.smart_calendar.common.domain.JwtBlacklistManagerService;
import dev.bti.smart_calendar.common.domain.JwtService;
import dev.bti.smart_calendar.common.dto.SuccessResponse;
import dev.bti.smart_calendar.common.exceptions.ApiException;
import dev.bti.smart_calendar.common.exceptions.InvalidTokenApiException;
import dev.bti.smart_calendar.common.util.PublicPathProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@Order(-50)
public class JwtAuthenticationFilter implements WebFilter {

    private static final AntPathMatcher matcher = new AntPathMatcher();

    private final PublicPathProvider publicPathProvider;
    private final JwtService jwtService;
    private final ReactiveUserDetailsService userDetailsService;
    private final JwtBlacklistManagerService blacklistManager;

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    @NonNull
    public Mono<Void> filter(ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (isPublic(path)) {
            return chain.filter(exchange);
        }

        String accessToken = extractAccessToken(exchange);

        if (accessToken == null) {
            return unauthorized(exchange, "Access token is missing.", HttpStatus.UNAUTHORIZED);
        }

        try {
            if (!jwtService.isTokenValid(accessToken)) {
                throw new InvalidTokenApiException("Invalid or expired access token");
            }

            if (blacklistManager.isTokenBlacklisted(accessToken)) {
                throw new InvalidTokenApiException("This token has been revoked");
            }

            // In WebFlux, we chain the authentication process
            return authenticate(accessToken)
                    .flatMap(auth -> chain.filter(exchange)
                            // This replaces SecurityContextHolder.setAuthentication()
                            .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)))
                    .onErrorResume(e -> {
                        log.error("Unexpected auth error on path: {}", path, e);
                        return unauthorized(exchange, "Authentication failed", HttpStatus.UNAUTHORIZED);
                    });

        } catch (ApiException e) {
            log.warn("Auth error: {}", e.getMessage());
            return unauthorized(exchange, e.getMessage(), e.getStatus());
        } catch (Exception e) {
            log.error("Unexpected error on path: {}", path, e);
            return unauthorized(exchange, "Authentication failed", HttpStatus.UNAUTHORIZED);
        }
    }

    private Mono<UsernamePasswordAuthenticationToken> authenticate(String jwt) {
        String userId = jwtService.extractUserId(jwt);

        return userDetailsService.findByUsername(userId).map(userDetails -> {
            Object rolesClaim = jwtService.extractAllClaims(jwt).get("roles");

            List<String> roles = rolesClaim != null
                    ? mapper.convertValue(rolesClaim, new TypeReference<>() {
            })
                    : List.of();

            var authorities = roles.stream()
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();

            return new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
        });
    }

    private boolean isPublic(String path) {
        return publicPathProvider.getPublicPaths()
                .stream()
                .anyMatch(p -> matcher.match(p, path));
    }

    private String extractAccessToken(ServerWebExchange exchange) {
        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }

        HttpCookie cookie = exchange.getRequest().getCookies().getFirst("access_token");
        if (cookie != null) {
            return cookie.getValue();
        }

        return null;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        SuccessResponse<?> res = SuccessResponse.builder()
                .success(false)
                .message(msg)
                .build();

        try {
            byte[] bytes = mapper.writeValueAsBytes(res);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            byte[] bytes = "{\"success\":false,\"message\":\"Auth error\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }
}