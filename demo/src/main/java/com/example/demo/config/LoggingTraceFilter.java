package com.example.demo.config;

import brave.Tracer;
import brave.propagation.TraceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoggingTraceFilter implements GlobalFilter, Ordered {

    private final Tracer tracer;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        return chain.filter(exchange)
                .doOnSubscribe(sub -> {
                    TraceContext ctx = tracer.currentSpan() != null ? tracer.currentSpan().context() : null;
                    if (ctx != null) {
                        log.info(">>> [traceId={}, spanId={}] URI={}",
                                ctx.traceIdString(),
                                ctx.spanIdString(),
                                exchange.getRequest().getURI());
                    } else {
                        log.warn(">>> No trace context available for URI={}", exchange.getRequest().getURI());
                    }
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}

