package com.example.apigateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Configuration
public class GatewayFilters {

    private static final Logger log = LoggerFactory.getLogger(GatewayFilters.class);

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public GlobalFilter loggingAndHeaderFilter() {
        return (exchange, chain) -> {
            String method = exchange.getRequest().getMethodValue();
            String path = exchange.getRequest().getURI().getPath();
            String ts = Instant.now().toString();

            log.info("Gateway request: {} {} at {}", method, path, ts);

            ServerWebExchange mutated = exchange.mutate()
                    .request(req -> req.headers(headers -> headers.add("X-Gateway-Request-Start", ts)))
                    .build();

            return chain.filter(mutated).then(Mono.fromRunnable(() -> {
                int status = mutated.getResponse().getRawStatusCode() != null
                        ? mutated.getResponse().getRawStatusCode()
                        : 0;
                log.info("Gateway response: {} {} -> {}", method, path, status);
            }));
        };
    }
}
