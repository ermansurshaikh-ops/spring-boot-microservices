package com.ecommerce.orderservice.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.PaymentFeignClient;
import com.ecommerce.orderservice.client.PaymentFeignClient.PaymentRequest;
import com.ecommerce.orderservice.client.PaymentFeignClient.PaymentResponse;
import com.ecommerce.orderservice.dto.OrderRequest;
import com.ecommerce.orderservice.exception.ResourceNotFoundException;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.repository.OrderRepository;

import feign.FeignException;
import com.ecommerce.orderservice.exception.PaymentServiceUnavailableException;

@Service
public class OrderService {

    private final ProductClient productClient;
    private final PaymentFeignClient paymentFeignClient;
    private final OrderRepository orderRepository;
    private final IdempotencyService idempotencyService;
    private final RequestFingerprint requestFingerprint;

    public OrderService(
            ProductClient productClient,
            PaymentFeignClient paymentFeignClient,
            OrderRepository orderRepository,
			IdempotencyService idempotencyService,
						RequestFingerprint requestFingerprint) {
        this.productClient = productClient;
        this.paymentFeignClient = paymentFeignClient;
        this.orderRepository = orderRepository;
        this.idempotencyService = idempotencyService;
		this.requestFingerprint = new RequestFingerprint();
    }


public Map<String, Object> createOrder(
        OrderRequest request,
        String correlationId,
        String idempotencyKey) {

    String redisKey = "idempotency:order:" + idempotencyKey;

    String fingerprint = requestFingerprint.generate(
            request.getProductId(),
            request.getQuantity()
    );

    // Check whether this request was already processed
    Map<String, Object> cachedResponse =
            checkIdempotency(redisKey, fingerprint);

    if (cachedResponse != null) {
        return cachedResponse;
    }

    // Fetch product details
    Map product;

    try {
        product = productClient.getProduct(
                request.getProductId(),
                correlationId
        );
    } catch (RuntimeException ex) {
        idempotencyService.removeKey(redisKey);
        throw ex;
    }

    BigDecimal unitPrice =
            new BigDecimal(product.get("price").toString());

    BigDecimal totalAmount = unitPrice.multiply(
            BigDecimal.valueOf(request.getQuantity())
    );

    // Save order first to generate its database ID
    Order order = new Order();
    order.setProductId(request.getProductId());
    order.setQuantity(request.getQuantity());
    order.setTotalAmount(totalAmount);
    order.setStatus("PENDING");

    Order savedOrder = orderRepository.save(order);

    // Process payment using generated order ID
    PaymentResponse payment;

    try {
        payment = paymentFeignClient.processPayment(
                new PaymentRequest(savedOrder.getId(), totalAmount),
                correlationId
        );

    } catch (FeignException ex) {

        // Payment Service communication/error handling
        savedOrder.setStatus("PAYMENT_PENDING");
        orderRepository.save(savedOrder);

        Map<String, Object> pendingResponse = Map.of(
                "orderId", savedOrder.getId(),
                "productId", savedOrder.getProductId(),
                "quantity", savedOrder.getQuantity(),
                "totalAmount", savedOrder.getTotalAmount(),
                "status", savedOrder.getStatus(),
                "payment", "PENDING"
        );

        idempotencyService.saveResponse(
                redisKey,
                fingerprint,
                pendingResponse
        );

        throw new PaymentServiceUnavailableException(
                "Payment Service is currently unavailable. Order ID: "
                        + savedOrder.getId()
        );
    }

    // Update order based on payment result
    String orderStatus = payment.status().equals("SUCCESS")
            ? "CREATED"
            : "PAYMENT_FAILED";

    savedOrder.setStatus(orderStatus);
    orderRepository.save(savedOrder);

    // Prepare final response
    Map<String, Object> response = Map.of(
            "orderId", savedOrder.getId(),
            "productId", savedOrder.getProductId(),
            "quantity", savedOrder.getQuantity(),
            "totalAmount", savedOrder.getTotalAmount(),
            "status", savedOrder.getStatus(),
            "product", product,
            "payment", payment
    );

    // Cache completed response for idempotency
    idempotencyService.saveResponse(
            redisKey,
            fingerprint,
            response
    );

    return response;
}

    
    
    public Order getOrderById(Long orderId, String correlationId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + orderId));
    }
    
    public Map<String, Object> retryPayment(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId));

        if (!order.getStatus().equals("PAYMENT_PENDING")) {
            throw new IllegalStateException(
                    "Payment retry is allowed only for PAYMENT_PENDING orders");
        }

        PaymentResponse payment;

        try {
            payment = paymentFeignClient.processPayment(
                    new PaymentRequest(order.getId(), order.getTotalAmount()), null);

        } catch (FeignException ex) {
            throw new PaymentServiceUnavailableException(
                    "Payment Service is currently unavailable. Order ID: "
                            + order.getId());
        }

        order.setStatus(payment.status().equals("SUCCESS")
                ? "CREATED"
                : "PAYMENT_FAILED");

        orderRepository.save(order);

        return Map.of(
                "orderId", order.getId(),
                "status", order.getStatus(),
                "payment", payment
        );
    }
    

@SuppressWarnings("unchecked")
private Map<String, Object> checkIdempotency(
        String redisKey,
        String fingerprint) {

    IdempotencyRecord existingRecord =
            idempotencyService.getRecord(redisKey);

    if (existingRecord != null) {

        if (!existingRecord.getRequestFingerprint().equals(fingerprint)) {
            throw new IllegalArgumentException(
                    "Idempotency key reused with a different request");
        }

        if ("COMPLETED".equals(existingRecord.getStatus())) {
            return (Map<String, Object>) existingRecord.getResponse();
        }

        throw new IllegalStateException(
                "Request is already being processed");
    }

    boolean reserved = idempotencyService.markInProgress(
            redisKey, fingerprint);

    if (!reserved) {
        throw new IllegalStateException(
                "Request is already being processed");
    }

    return null;
}

}