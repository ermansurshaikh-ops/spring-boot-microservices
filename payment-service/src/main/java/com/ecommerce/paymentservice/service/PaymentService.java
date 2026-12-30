package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.dto.PaymentRequest;
import com.ecommerce.paymentservice.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse processPayment(PaymentRequest request, String correlationId);
}