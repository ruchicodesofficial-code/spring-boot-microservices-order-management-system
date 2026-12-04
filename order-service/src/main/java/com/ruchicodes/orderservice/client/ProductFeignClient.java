package com.ruchicodes.orderservice.client;


import com.ruchicodes.orderservice.dto.response.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "product-service",
        url = "${services.product.base-url}"
)
public interface ProductFeignClient {

    @GetMapping("/api/products/{id}")
    ProductResponse getProductById(@PathVariable("id") long productId);
}
