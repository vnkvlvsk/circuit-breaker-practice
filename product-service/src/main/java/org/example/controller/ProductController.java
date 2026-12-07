package org.example.controller;

import org.example.dto.ProductDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final Map<Long, ProductDto> products = Map.of(
            1L, new ProductDto(1L, "Laptop", new BigDecimal("1500.00")),
            2L, new ProductDto(2L, "Phone", new BigDecimal("800.00"))
    );

    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable Long id) {
        System.out.println("Product-service: request for product " + id);
        return products.get(id);
    }
}
