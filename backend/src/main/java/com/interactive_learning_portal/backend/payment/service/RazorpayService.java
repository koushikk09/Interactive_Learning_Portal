package com.interactive_learning_portal.backend.payment.service;

import com.interactive_learning_portal.backend.payment.config.RazorpayConfig;
import com.interactive_learning_portal.backend.payment.exception.PaymentException;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayService {

    private final RazorpayClient razorpayClient;
    private final RazorpayConfig razorpayConfig;

    /**
     * Create a Razorpay order.
     * Amount must be in paise (INR * 100).
     *
     * @param amountInRupees course price in rupees
     * @param currency       e.g. "INR"
     * @param receiptId      our internal order reference (e.g. "order_<internalId>")
     * @return Razorpay Order object
     */
    public Order createRazorpayOrder(BigDecimal amountInRupees, String currency, String receiptId) {
        try {
            long amountInPaise = amountInRupees.multiply(BigDecimal.valueOf(100)).longValue();

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", currency);
            orderRequest.put("receipt", receiptId);
            orderRequest.put("payment_capture", 1); // auto capture

            log.info("Creating Razorpay order | receipt={} amount={}paise currency={}",
                    receiptId, amountInPaise, currency);

            Order order = razorpayClient.orders.create(orderRequest);
            log.info("Razorpay order created | razorpayOrderId={}", order.get("id").toString());
            return order;

        } catch (RazorpayException e) {
            log.error("Failed to create Razorpay order | receipt={} error={}", receiptId, e.getMessage());
            throw new PaymentException("RAZORPAY_ORDER_FAILED",
                    "Failed to create payment order. Please try again.");
        }
    }

    /**
     * Verify the payment signature returned by Razorpay checkout.
     * HMAC-SHA256 of "razorpayOrderId|razorpayPaymentId" using keySecret.
     *
     * @param razorpayOrderId   order ID from Razorpay
     * @param razorpayPaymentId payment ID from Razorpay
     * @param signature         signature from Razorpay checkout callback
     * @return true if signature is valid
     */
    public boolean verifyPaymentSignature(String razorpayOrderId,
                                          String razorpayPaymentId,
                                          String signature) {
        try {
            String payload = razorpayOrderId + "|" + razorpayPaymentId;
            String generated = hmacSha256(payload, razorpayConfig.getKeySecret());
            boolean valid = generated.equals(signature);
            if (!valid) {
                log.warn("Signature mismatch | orderId={} paymentId={}", razorpayOrderId, razorpayPaymentId);
            }
            return valid;
        } catch (Exception e) {
            log.error("Signature verification error: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verify the Razorpay webhook signature.
     * HMAC-SHA256 of raw request body using webhookSecret.
     *
     * @param rawBody          raw JSON body bytes from Razorpay
     * @param webhookSignature X-Razorpay-Signature header value
     * @return true if signature is valid
     */
    public boolean verifyWebhookSignature(String rawBody, String webhookSignature) {
        try {
            String generated = hmacSha256(rawBody, razorpayConfig.getWebhookSecret());
            boolean valid = generated.equals(webhookSignature);
            if (!valid) {
                log.warn("Webhook signature mismatch | expected={} got={}", generated, webhookSignature);
            }
            return valid;
        } catch (Exception e) {
            log.error("Webhook signature verification error: {}", e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------

    private String hmacSha256(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}