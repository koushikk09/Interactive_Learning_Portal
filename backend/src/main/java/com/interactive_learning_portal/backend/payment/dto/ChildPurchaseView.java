package com.interactive_learning_portal.backend.payment.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChildPurchaseView {

    // Child/Student info
    private Long studentId;
    private String studentName;
    private String studentEmail;

    // Course info
    private Long courseId;
    private String courseTitle;
    private String courseThumbnail;
    private String examName;
    private String subjectName;

    // Purchase details
    private Long purchaseId;
    private String purchaseDate;
    private String expiryDate;          // null = Lifetime access
    private Boolean isActive;
    private String accessType;          // DIRECT / BUNDLE

    // Billing
    private String amountPaid;          // formatted: "₹999.00"
    private String currency;

    // Invoice
    private String invoiceNumber;       // null if invoice not yet generated
}