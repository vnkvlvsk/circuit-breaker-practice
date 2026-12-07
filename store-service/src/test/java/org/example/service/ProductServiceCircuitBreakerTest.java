package org.example.service;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.example.dto.ProductDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "product-service.url=http://localhost:1")
class ProductServiceCircuitBreakerTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {
        circuitBreaker = circuitBreakerRegistry.circuitBreaker("productService");
        circuitBreaker.reset();
    }

    @Test
    void getById_serviceDown_returnsFallback() {
        ProductDto product = productService.getById(1L);

        assertEquals(1L, product.id());
        assertEquals("Product temporarily unavailable", product.name());
        assertEquals(BigDecimal.ZERO, product.price());
    }

    @Test
    void getById_fewErrors_circuitStaysClosed() {
        for (int i = 0; i < 4; i++) {
            productService.getById(1L);
        }

        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
    }

    @Test
    void getById_fiveErrors_circuitOpens() {
        for (int i = 0; i < 5; i++) {
            productService.getById(1L);
        }

        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
    }

    @Test
    void getById_circuitOpen_returnsFallbackWithoutCallingService() {
        circuitBreaker.transitionToOpenState();

        ProductDto product = productService.getById(1L);

        assertEquals("Product temporarily unavailable", product.name());
        assertEquals(1, circuitBreaker.getMetrics().getNumberOfNotPermittedCalls());
    }
}
