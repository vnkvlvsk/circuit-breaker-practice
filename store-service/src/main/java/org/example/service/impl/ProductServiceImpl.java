package org.example.service.impl;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.example.dto.ProductDto;
import org.example.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
public class ProductServiceImpl implements ProductService {

    private final RestClient productRestClient;

    public ProductServiceImpl(RestClient productRestClient) {
        this.productRestClient = productRestClient;
    }

    @Override
    @CircuitBreaker(name = "productService", fallbackMethod = "getByIdFallback")
    public ProductDto getById(Long id) {
        System.out.println("Store-service: calling product-service for product " + id);
        return productRestClient.get()
                .uri("/api/products/{id}", id)
                .retrieve()
                .body(ProductDto.class);
    }

    private ProductDto getByIdFallback(Long id, Throwable e) {
        System.out.println("Fallback for product " + id + ", reason: " + e.getClass().getSimpleName());
        return new ProductDto(id, "Product temporarily unavailable", BigDecimal.ZERO);
    }
}
