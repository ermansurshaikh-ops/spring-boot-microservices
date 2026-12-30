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

import com.ecommerce.orderservice.dto.OrderRequest;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {


	private final OrderService orderService;

	public OrderController(OrderService orderService) {
	    this.orderService = orderService;
	    
	}


@PostMapping
public Map<String, Object> createOrder(
        @Valid @RequestBody OrderRequest request,
        @RequestHeader("X-Correlation-ID") String correlationId,
        @RequestHeader("Idempotency-Key") String idempotencyKey) {

    System.out.println("Creating Order | Correlation ID: " + correlationId);

    return orderService.createOrder(request, correlationId, idempotencyKey);
}

	
	
	@GetMapping("/{id}")
	public Order getOrder(
	        @PathVariable Long id,
	        @RequestHeader("X-Correlation-ID") String correlationId) {

	    System.out.println("Order Service | Correlation ID: " + correlationId);

	    return orderService.getOrderById(id, correlationId);
	}

	@GetMapping("/admin")
	@PreAuthorize("hasRole('ADMIN')")
	public Map<String, String> adminDashboard() {
		return Map.of("message", "Welcome Admin", "access", "ADMIN_ONLY");
	}
	
	@PostMapping("/{id}/retry-payment")
	public Map<String, Object> retryPayment(@PathVariable Long id) {
	    return orderService.retryPayment(id);
	}
}
