package com.ruchicodes.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class RequestIdGlobalFilter implements GlobalFilter, Ordered {
    private static final Logger log = LoggerFactory.getLogger(RequestIdGlobalFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String requestId = UUID.randomUUID().toString();
        String  path = exchange.getRequest()
                .getURI().
                getPath();
        long startTime = System.nanoTime();

        //add request id to downstream request
        ServerHttpRequest request = exchange.getRequest()
                .mutate()
                .headers(headers->
                        headers.set("X-Request-Id",requestId))
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(request)
                .build();

        //add request id to client response
        mutatedExchange.getResponse()
                .getHeaders()
                .set("X-Request-Id",requestId);

        //pre-processing
        log.info("[GLOBAL PRE] Request ID: {},Method: {}, Path: {}",requestId,request.getMethod(),path);
        return chain.filter(mutatedExchange)
                .doFinally(signalType -> {
                    long duration = (System.nanoTime()-startTime)/1_000_000;
                    log.info("[GLOBAL POST] Request ID: {}, Status: {}, Duration: {} ms, Signal: {}",
                            requestId,
                            mutatedExchange.getResponse().getStatusCode(),
                            duration,
                            signalType);
                });
    }

    @Override
    public int getOrder(){
        return -1;
    }
}
