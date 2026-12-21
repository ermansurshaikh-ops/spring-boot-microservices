package com.ecommerce.orderservice.controller;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.dto.OrderRequest;
import com.ecommerce.orderservice.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final ProductClient productClient;

    public OrderController(ProductClient productClient) {
        this.productClient = productClient;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOrder(@PathVariable Long id, @RequestHeader("X-Correlation-ID") String correlationId) {
    	System.out.println("Order Service | Correlation ID: " + correlationId);
    	
    	
    	if (!id.equals(101L)) { 
    	    throw new ResourceNotFoundException(
    	            "Order not found with id: " + id);
    	}
    	
    	
    	
        Map product = productClient.getProduct(1L, correlationId);

        return Map.of(
                "orderId", id,
                "quantity", 2,
                "status", "CREATED",
                "product", product
        );
    }
    
    @PostMapping
    public Map<String, Object> createOrder(
            @Valid @RequestBody OrderRequest request,
            @RequestHeader("X-Correlation-ID") String correlationId) {

        System.out.println("Creating Order | Correlation ID: " + correlationId);

        Map product = productClient.getProduct(
                request.getProductId(), correlationId);

        return Map.of(
                "productId", request.getProductId(),
                "quantity", request.getQuantity(),
                "status", "CREATED",
                "product", product
        );
    }
    
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminDashboard() {
        return Map.of(
                "message", "Welcome Admin",
                "access", "ADMIN_ONLY"
        );
    }
}
