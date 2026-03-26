package com.interactive_learning_portal.backend.payment.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponse {

    private String status;          // SUCCESS / FAILED
    private String message;
    private Long purchaseId;
    private String invoiceNumber;
    private String courseTitle;
    private String expiryDate;      // null if lifetime
}