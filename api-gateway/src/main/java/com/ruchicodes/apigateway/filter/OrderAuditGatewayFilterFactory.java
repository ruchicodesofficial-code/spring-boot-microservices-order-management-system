package com.ruchicodes.apigateway.filter;

import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import  org.slf4j.Logger;

@Component
public class OrderAuditGatewayFilterFactory extends AbstractGatewayFilterFactory<OrderAuditGatewayFilterFactory.Config> {
    private static final Logger log = LoggerFactory.getLogger(OrderAuditGatewayFilterFactory.class);

    public OrderAuditGatewayFilterFactory(){
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config){
        return(exchange,chain)->{
            String path = exchange.getRequest()
                    .getURI()
                    .getPath();

            long startTime = System.nanoTime();

            //pre-processing
            log.info("[PRE] incoming request: {}",path);
            return chain.filter(exchange)
                    .then(Mono.fromRunnable(()->{
                        //Post-processing
                        long duration = (System.nanoTime()- startTime)/1_000_000;
                        log.info("[POST] Request completed. Path:{}, Status: {}, Duration: {} ms",path,
                                exchange.getResponse().getStatusCode(),duration);
                    }));
        };
    }
    public static class Config{

    }
}
