package com.example.demo.config;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import brave.Tracer;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class TraceLoggingFilter implements GlobalFilter, Ordered {

    private final Tracer tracer;

    public TraceLoggingFilter(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return Mono.deferContextual(contextView -> {
            // Lấy traceId hiện tại
            String traceId = tracer.currentSpan() != null ? tracer.currentSpan().context().traceIdString() : "N/A";

            System.out.println(">>> TraceId in Gateway filter: " + traceId);

            return chain.filter(exchange);
        });
    }

    @Override
    public int getOrder() {
        return -1; // Đảm bảo filter chạy sớm
    }
}

