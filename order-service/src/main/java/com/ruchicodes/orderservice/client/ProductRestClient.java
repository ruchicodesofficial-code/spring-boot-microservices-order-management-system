//package com.ruchicodes.orderservice.client;
//
//import com.ruchicodes.orderservice.dto.response.ProductResponse;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//import org.springframework.web.client.RestClient;
//
//
//@Component
//@RequiredArgsConstructor
//public class ProductRestClient {
//    private final RestClient productRestClient;
//
//
//    public ProductResponse getProductById(Long productId){
//        return productRestClient
//                .get()
//                .uri("/api/products/{id}", productId)
//                .retrieve()
//                .body(ProductResponse.class);
//    }
//}
