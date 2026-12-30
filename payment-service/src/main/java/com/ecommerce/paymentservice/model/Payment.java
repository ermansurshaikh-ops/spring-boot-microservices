package com.ecommerce.paymentservice.model;

import java.math.BigDecimal;

import com.ecommerce.paymentservice.enums.PaymentStatus;

import jakarta.persistence.*;

@Entity
@Table(
	    name = "payments",
	    uniqueConstraints = {
	        @UniqueConstraint(
	            name = "uk_payment_order_id",
	            columnNames = "order_id"
	        )
	    }
	)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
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