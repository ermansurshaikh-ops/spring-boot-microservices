package com.ecommerce.orderservice.controller;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.orderservice.client.ProductClient;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final ProductClient productClient;

    public OrderController(ProductClient productClient) {
        this.productClient = productClient;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOrder(@PathVariable Long id) {

        Map product = productClient.getProduct(1L);

        return Map.of(
                "orderId", id,
                "quantity", 2,
                "status", "CREATED",
                "product", product
        );
    }
}
