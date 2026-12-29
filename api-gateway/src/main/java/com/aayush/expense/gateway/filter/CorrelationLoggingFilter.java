package com.aayush.expense.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Cross-cutting observability filter:
 * Attaches a unique X-Correlation-Id header to every request and logs latency.
 */
@Component
public class CorrelationLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorrelationLoggingFilter.class);
    private static final String CORRELATION_HEADER = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.currentTimeMillis();
        String correlationId = exchange.getRequest().getHeaders().getFirst(CORRELATION_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString().substring(0, 8);
        }

        String finalCorrelationId = correlationId;
        ServerWebExchange mutated = exchange.mutate()
                .request(r -> r.header(CORRELATION_HEADER, finalCorrelationId))
                .build();

        return chain.filter(mutated).then(Mono.fromRunnable(() -> {
            long elapsed = System.currentTimeMillis() - start;
            log.info("[{}] {} {} -> {} ({} ms)",
                    finalCorrelationId,
                    mutated.getRequest().getMethod(),
                    mutated.getRequest().getURI().getPath(),
                    mutated.getResponse().getStatusCode(),
                    elapsed);
        }));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
