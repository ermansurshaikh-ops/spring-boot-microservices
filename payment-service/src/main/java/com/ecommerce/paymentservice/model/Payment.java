package com.ecommerce.paymentservice.model;

import com.ecommerce.paymentservice.enums.PaymentStatus;
import java.math.BigDecimal;

public class Payment {

    private Long id;
    private Long orderId;
    private BigDecimal amount;
    private PaymentStatus status;

   
    public Long getId() {
		return id;
	}
    
    public void setId(Long id) {
		this.id = id;
	}
    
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

	public PaymentStatus getStatus() {
		return status;
	}

	public void setStatus(PaymentStatus status) {
		this.status = status;
	}
	
    
}