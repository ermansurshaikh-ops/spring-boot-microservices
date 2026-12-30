package com.ecommerce.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.math.BigDecimal;

@FeignClient(name = "PAYMENT-SERVICE")
public interface PaymentFeignClient {

	@PostMapping("/api/v1/payments")
	PaymentResponse processPayment(
	        @RequestBody PaymentRequest request,
	        @RequestHeader("X-Correlation-ID") String correlationId
	);

    record PaymentRequest(Long orderId, BigDecimal amount) {}

    record PaymentResponse(
            Long paymentId,
            Long orderId,
            BigDecimal amount,
            String status
    ) {}
}