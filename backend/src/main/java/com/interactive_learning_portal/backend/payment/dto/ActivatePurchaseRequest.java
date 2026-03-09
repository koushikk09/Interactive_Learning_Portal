package com.interactive_learning_portal.backend.payment.dto;

import lombok.Data;

@Data
public class ActivatePurchaseRequest {
    private Long studentId;
    private Long courseId;
    private String razorpayPaymentId;
    private Double amountPaid;
    private Integer validityDays;   // null = lifetime
}