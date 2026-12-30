package com.ecommerce.paymentservice.service;

import java.math.BigDecimal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.ecommerce.paymentservice.dto.PaymentRequest;
import com.ecommerce.paymentservice.dto.PaymentResponse;
import com.ecommerce.paymentservice.enums.PaymentStatus;
import com.ecommerce.paymentservice.model.Payment;
import com.ecommerce.paymentservice.repository.PaymentRepository;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public PaymentResponse processPayment(PaymentRequest request, String correlationId) {

    	Payment existingPayment = paymentRepository
    	        .findByOrderId(request.getOrderId())
    	        .orElse(null);

    	if (existingPayment != null) {

    	    if (existingPayment.getAmount().compareTo(request.getAmount()) != 0) {
    	        throw new IllegalArgumentException(
    	                "Order ID already has a payment with a different amount");
    	    }

    	    return mapToResponse(existingPayment);
    	}
    	
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());

        if (request.getAmount().compareTo(new BigDecimal("100000")) > 0) {
            payment.setStatus(PaymentStatus.FAILED);
        } else {
            payment.setStatus(PaymentStatus.SUCCESS);
        }

        Payment savedPayment;

        try {
            savedPayment = paymentRepository.saveAndFlush(payment);
        } catch (DataIntegrityViolationException ex) {

            Payment duplicatePayment = paymentRepository
                    .findByOrderId(request.getOrderId())
                    .orElseThrow(() -> ex);

            return mapToResponse(duplicatePayment);
        }

        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(savedPayment.getId());
        response.setOrderId(savedPayment.getOrderId());
        response.setAmount(savedPayment.getAmount());
        response.setStatus(savedPayment.getStatus());

        return response;
    }
    
    
    
    private PaymentResponse mapToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());

        return response;
    }
}