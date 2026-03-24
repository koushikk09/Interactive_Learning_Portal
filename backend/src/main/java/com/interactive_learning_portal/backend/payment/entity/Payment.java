package com.interactive_learning_portal.backend.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private PaymentOrder order;

    @Column(name = "razorpay_payment_id", unique = true, nullable = false)
    private String razorpayPaymentId;

    // Stored for fraud audit trail and dispute resolution with Razorpay
    @Column(name = "razorpay_signature", length = 512)
    private String razorpaySignature;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;  // card, upi, netbanking, wallet

    @Column(length = 100)
    private String bank;

    @Column(length = 100)
    private String wallet;

    // UPI VPA (Virtual Payment Address) if applicable
    @Column(length = 100)
    private String vpa;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "platform_fee", precision = 10, scale = 2)
    private BigDecimal platformFee = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "payment_time")
    private LocalDateTime paymentTime;

    // Idempotency flag — prevents duplicate webhook processing
    @Column(name = "webhook_verified")
    private Boolean webhookVerified = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PaymentStatus {
        SUCCESS, FAILED, REFUNDED
    }
}