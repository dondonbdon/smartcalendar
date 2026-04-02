package dev.bti.smart_calendar.filters;

import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@Order(-90)
public class BotDefenderFilter implements WebFilter {

    private static final List<String> BLOCKED_AGENTS = List.of(
            "curl", "wget", "python-requests", "postmanruntime",
            "nmap", "sqlmap", "zgrab", "masscan", "nikto"
    );

    @Override
    @NonNull
    public Mono<Void> filter(ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String userAgent = exchange.getRequest().getHeaders().getFirst("User-Agent");

        if (userAgent == null || userAgent.isBlank()) {
            return dropConnection(exchange);
        }

        String lowerAgent = userAgent.toLowerCase();
        for (String badAgent : BLOCKED_AGENTS) {
            if (lowerAgent.contains(badAgent)) {
                return dropConnection(exchange);
            }
        }

        return chain.filter(exchange);
    }

    private Mono<Void> dropConnection(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
    }
}