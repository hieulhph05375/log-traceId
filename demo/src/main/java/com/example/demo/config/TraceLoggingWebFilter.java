package com.example.demo.config;

import brave.Tracer;
import brave.propagation.TraceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class TraceLoggingWebFilter implements WebFilter {

    private final Tracer tracer;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        TraceContext ctx = tracer.currentSpan() != null ? tracer.currentSpan().context() : null;

        if (ctx != null) {
            log.info("[traceId={}, spanId={}] URI={}",
                    ctx.traceIdString(),
                    ctx.spanIdString(),
                    exchange.getRequest().getURI());
        } else {
            log.warn(">>> No trace context in WebFilter for URI={}", exchange.getRequest().getURI());
        }

        return chain.filter(exchange);
    }
}
