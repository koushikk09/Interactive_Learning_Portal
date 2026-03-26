package com.interactive_learning_portal.backend.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Razorpay webhook payload structure.
 * Razorpay sends JSON with event type and nested payload.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WebhookPayload {

    private String entity;
    private String event;           // e.g. "payment.captured", "payment.failed"

    @JsonProperty("payload")
    private PayloadWrapper payload;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PayloadWrapper {
        private PaymentEntity payment;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PaymentEntity {
        private PaymentItem entity;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PaymentItem {
        private String id;                  // razorpay_payment_id
        @JsonProperty("order_id")
        private String orderId;             // razorpay_order_id
        private String status;              // captured / failed
        private Long amount;                // in paise
        private String currency;
        private String method;              // card, upi, netbanking, wallet
        private String bank;
        private String wallet;
        private String vpa;
        @JsonProperty("error_description")
        private String errorDescription;
        @JsonProperty("captured")
        private Boolean captured;
    }
}