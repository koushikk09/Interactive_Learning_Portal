package com.interactive_learning_portal.backend.payment.repository;

import com.interactive_learning_portal.backend.payment.entity.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    Optional<PaymentOrder> findByRazorpayOrderId(String razorpayOrderId);

    List<PaymentOrder> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    /**
     * Check if student already has a CREATED (pending) order for this course.
     * Used to prevent duplicate order creation.
     */
    @Query("""
        SELECT po FROM PaymentOrder po
        WHERE po.student.id = :studentId
          AND po.course.id  = :courseId
          AND po.status     = com.interactive_learning_portal.backend.payment.entity.PaymentOrder.OrderStatus.CREATED
        ORDER BY po.createdAt DESC
    """)
    List<PaymentOrder> findPendingOrdersForStudentAndCourse(
            @Param("studentId") Long studentId,
            @Param("courseId") Long courseId);

    @Query("""
        SELECT po FROM PaymentOrder po
        JOIN FETCH po.course
        JOIN FETCH po.student
        WHERE po.id = :orderId
    """)
    Optional<PaymentOrder> findByIdWithDetails(@Param("orderId") Long orderId);
}