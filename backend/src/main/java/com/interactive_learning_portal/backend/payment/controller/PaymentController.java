package com.interactive_learning_portal.backend.payment.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.payment.dto.*;
import com.interactive_learning_portal.backend.payment.exception.PaymentException;
import com.interactive_learning_portal.backend.payment.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    // =========================================================
    // POST /api/payments/create-order
    // Student clicks "Buy Now" → creates Razorpay order
    // =========================================================

    @PostMapping("/create-order")
    public ResponseEntity<CreateOrderResponse> createOrder(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateOrderRequest request) {

        log.info("Create order request | userId={} courseId={}",
                userDetails.getId(), request.getCourseId());

        CreateOrderResponse response = paymentService.createOrder(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    // =========================================================
    // POST /api/payments/verify
    // Frontend calls after Razorpay checkout success
    // =========================================================

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody VerifyPaymentRequest request) {

        log.info("Verify payment request | userId={} razorpayOrderId={}",
                userDetails.getId(), request.getRazorpayOrderId());

        PaymentResponse response = paymentService.verifyPayment(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    // =========================================================
    // POST /api/payments/webhook
    // Razorpay calls this (no JWT auth — verified by signature)
    // IMPORTANT: exclude this path from JWT filter (already done below via shouldNotFilter)
    // =========================================================

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, String>> handleWebhook(
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String webhookSignature,
            @RequestBody String rawBody) {

        log.info("Webhook received | signaturePresent={}", webhookSignature != null);

        if (webhookSignature == null || webhookSignature.isBlank()) {
            log.error("Webhook missing X-Razorpay-Signature header");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Missing webhook signature"));
        }

        try {
            WebhookPayload payload = objectMapper.readValue(rawBody, WebhookPayload.class);
            paymentService.handleWebhook(rawBody, webhookSignature, payload);
            return ResponseEntity.ok(Map.of("status", "ok"));

        } catch (PaymentException ex) {
            log.error("Webhook PaymentException: {}", ex.getMessage());
            // Return 200 to Razorpay anyway to stop retries for signature failures
            return ResponseEntity.ok(Map.of("status", "ignored", "reason", ex.getMessage()));

        } catch (Exception ex) {
            log.error("Webhook processing error: {}", ex.getMessage(), ex);
            // Return 200 so Razorpay doesn't retry indefinitely
            return ResponseEntity.ok(Map.of("status", "error", "reason", ex.getMessage()));
        }
    }

    // =========================================================
    // GET /api/payments/invoice/{orderId}
    // Student or parent can get invoice for a completed order
    // =========================================================

    @GetMapping("/invoice/{orderId}")
    public ResponseEntity<InvoiceResponse> getInvoice(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long orderId) {

        log.info("Invoice request | userId={} orderId={}", userDetails.getId(), orderId);

        InvoiceResponse invoice = paymentService.generateInvoice(orderId, userDetails.getId());
        return ResponseEntity.ok(invoice);
    }

    // =========================================================
    // GET /api/payments/parent/children-purchases
    // Parent views all their children's purchases
    // =========================================================

    @GetMapping("/parent/children-purchases")
    public ResponseEntity<List<ChildPurchaseView>> getChildrenPurchases(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("Parent children purchases request | userId={}", userDetails.getId());

        List<ChildPurchaseView> purchases = paymentService
                .getChildPurchasesForParent(userDetails.getId());
        return ResponseEntity.ok(purchases);
    }
}