package com.interactive_learning_portal.backend.payment.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateOrderResponse {

    private Long internalOrderId;       // our DB payment_orders.id
    private String razorpayOrderId;     // pass to Razorpay checkout
    private Long amountInPaise;         // Razorpay works in paise (amount * 100)
    private String currency;
    private String courseTitle;
    private String keyId;               // Razorpay public key for frontend checkout init
}