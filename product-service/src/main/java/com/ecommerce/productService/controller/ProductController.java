
package com.ecommerce.productService.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@RefreshScope
public class ProductController {

    @Value("${product.catalog.name}")
    private String productName;

    @GetMapping("/{id}")
    public Map<String, Object> getProduct(
            @PathVariable Long id,
            @RequestHeader("X-Correlation-ID") String correlationId) {

        System.out.println("Product Service | Correlation ID: " + correlationId);

        return Map.of(
                "id", id,
                "name", productName,
                "price", 75000
        );
    }
}
