package com.interactive_learning_portal.backend.payment.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InvoiceResponse {

    private String invoiceNumber;
    private String invoiceDate;
    private String billingName;
    private String billingEmail;

    // Course info
    private String courseTitle;
    private String courseThumbnail;
    private String examName;
    private String subjectName;

    // Student info
    private String studentName;
    private String studentEmail;

    // Purchase info
    private String purchaseDate;
    private String expiryDate;          // null = Lifetime access
    private String accessType;          // DIRECT / BUNDLE

    // Amounts
    private String amountFormatted;     // e.g. "₹999.00"
    private String taxAmountFormatted;
    private String totalAmountFormatted;

    // Payment info
    private String paymentMethod;
    private String razorpayPaymentId;
    private String razorpayOrderId;
}