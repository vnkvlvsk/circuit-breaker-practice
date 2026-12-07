package org.example.controller;

import org.example.dto.ProductDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProductControllerTest {

    private final ProductController controller = new ProductController();

    @Test
    void getById_existingProduct_returnsProduct() {
        ProductDto product = controller.getById(1L);

        assertEquals(1L, product.id());
        assertEquals("Laptop", product.name());
        assertEquals(new BigDecimal("1500.00"), product.price());
    }

    @Test
    void getById_unknownProduct_returnsNull() {
        ProductDto product = controller.getById(999L);

        assertNull(product);
    }
}
