package com.interactive_learning_portal.backend.payment.repository;

import com.interactive_learning_portal.backend.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRazorpayPaymentId(String razorpayPaymentId);

    boolean existsByRazorpayPaymentId(String razorpayPaymentId);

    List<Payment> findByOrderId(Long orderId);

    /**
     * Find successful payment for an order (for idempotency check).
     */
    @Query("""
        SELECT p FROM Payment p
        WHERE p.order.id = :orderId
          AND p.status   = com.interactive_learning_portal.backend.payment.entity.Payment.PaymentStatus.SUCCESS
    """)
    Optional<Payment> findSuccessfulPaymentByOrderId(@Param("orderId") Long orderId);

    /**
     * Check if webhook was already processed for this Razorpay payment ID (idempotency).
     */
    @Query("""
        SELECT p FROM Payment p
        WHERE p.razorpayPaymentId = :razorpayPaymentId
          AND p.webhookVerified   = true
    """)
    Optional<Payment> findWebhookVerifiedPayment(@Param("razorpayPaymentId") String razorpayPaymentId);
}