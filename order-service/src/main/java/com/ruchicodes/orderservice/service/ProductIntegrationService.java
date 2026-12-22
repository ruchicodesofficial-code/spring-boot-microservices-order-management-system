package com.ruchicodes.orderservice.service;

import com.ruchicodes.orderservice.client.ProductFeignClient;
import com.ruchicodes.orderservice.dto.response.ProductResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Service
@RequiredArgsConstructor
public class ProductIntegrationService {
    private final ProductFeignClient productFeignClient;

    @Qualifier("productServiceExecutor")
    private final Executor productServiceExecutor;


    @Retry(
            name = "productService",
            fallbackMethod = "getProductByIdFallback"
    )
    @CircuitBreaker(name="productService")
    @TimeLimiter(name = "productService")
    public  CompletableFuture<ProductResponse> getProductById(Long productId){
        return CompletableFuture.supplyAsync(()->
                productFeignClient.getProductById(productId),productServiceExecutor);
    }

    private CompletableFuture<ProductResponse> getProductByIdFallback(Long productId, Throwable exception){
        System.out.println("Fallback executed for productId: "+productId);
        return CompletableFuture.failedFuture(new RuntimeException("Product Service is currently unavailable. Please try again later. ",exception));
    }

}
