package com.ecommerce.productService.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @GetMapping("/{id}")
    public Map<String, Object> getProduct(@PathVariable Long id , @RequestHeader("X-Correlation-ID") String correlationId) {
    	System.out.println("Product Service | Correlation ID: " + correlationId);
        return Map.of(
                "id", id,
                "name", "Laptop",
                "price", 75000
        );
    }
}