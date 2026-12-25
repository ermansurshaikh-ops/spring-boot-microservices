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

    public OrderService(
            ProductClient productClient,
            PaymentFeignClient paymentFeignClient,
            OrderRepository orderRepository) {
        this.productClient = productClient;
        this.paymentFeignClient = paymentFeignClient;
        this.orderRepository = orderRepository;
    }

    public Map<String, Object> createOrder(
            OrderRequest request, String correlationId) {

        Map product = productClient.getProduct(
                request.getProductId(), correlationId);

        BigDecimal unitPrice =
                new BigDecimal(product.get("price").toString());

        BigDecimal totalAmount = unitPrice.multiply(
                BigDecimal.valueOf(request.getQuantity()));

        // Save order first to generate its database ID
        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");

        Order savedOrder = orderRepository.save(order);

        // Use generated order ID for payment
        PaymentResponse payment;

        try {
            payment = paymentFeignClient.processPayment(
                    new PaymentRequest(savedOrder.getId(), totalAmount));

        } catch (FeignException  ex) {

            savedOrder.setStatus("PAYMENT_PENDING");
            orderRepository.save(savedOrder);

            throw new PaymentServiceUnavailableException(
                    "Payment Service is currently unavailable. Order ID: "
                            + savedOrder.getId());
        }

        String orderStatus = payment.status().equals("SUCCESS")
                ? "CREATED"
                : "PAYMENT_FAILED";

        savedOrder.setStatus(orderStatus);
        orderRepository.save(savedOrder);

        return Map.of(
                "orderId", savedOrder.getId(),
                "productId", savedOrder.getProductId(),
                "quantity", savedOrder.getQuantity(),
                "totalAmount", savedOrder.getTotalAmount(),
                "status", savedOrder.getStatus(),
                "product", product,
                "payment", payment
        );
        
    }
    
    
    public Order getOrderById(Long orderId) {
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
                    new PaymentRequest(order.getId(), order.getTotalAmount()));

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
}