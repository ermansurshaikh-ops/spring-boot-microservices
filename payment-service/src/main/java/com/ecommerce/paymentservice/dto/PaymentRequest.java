package com.ecommerce.paymentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class PaymentRequest {

    @NotNull
    private Long orderId;

    @NotNull
    @Positive
    private BigDecimal amount;

    // Getters and Setters
    
    public Long getOrderId() {
		return orderId;
	}
    
    public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}
    
    	public BigDecimal getAmount() {
		return amount;
	}
    	
    		public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
    		
    		
    		
}