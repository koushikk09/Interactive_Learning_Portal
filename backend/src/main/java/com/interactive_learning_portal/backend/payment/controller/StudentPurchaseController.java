package com.interactive_learning_portal.backend.payment.controller;

import com.interactive_learning_portal.backend.payment.dto.ActivatePurchaseRequest;
import com.interactive_learning_portal.backend.payment.entity.StudentPurchase;
import com.interactive_learning_portal.backend.payment.service.StudentPurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class StudentPurchaseController {

    private final StudentPurchaseService purchaseService;

    /**
     * Called by the payment gateway after Razorpay signature verification succeeds.
     * POST /api/purchases/activate
     *
     * Body: { studentId, courseId, razorpayPaymentId, amountPaid, validityDays }
     */
    @PostMapping("/activate")
    public ResponseEntity<Map<String, Object>> activatePurchase(
            @RequestBody ActivatePurchaseRequest req) {

        StudentPurchase purchase = purchaseService.activatePurchase(
                req.getStudentId(),
                req.getCourseId(),
                req.getRazorpayPaymentId(),
                req.getAmountPaid(),
                req.getValidityDays()
        );

        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "Course access activated!");
        body.put("data", Map.of(
                "purchaseId",  purchase.getId(),
                "courseId",    purchase.getCourse().getId(),
                "courseTitle", purchase.getCourse().getTitle(),
                "expiryDate",  purchase.getExpiryDate(),
                "isLifetime",  purchase.getExpiryDate() == null
        ));
        return ResponseEntity.status(201).body(body);
    }

    /**
     * Admin: deactivate a purchase on refund.
     * PUT /api/purchases/{purchaseId}/deactivate
     */
    @PutMapping("/{purchaseId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivatePurchase(@PathVariable Long purchaseId) {
        purchaseService.deactivatePurchase(purchaseId);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "Purchase deactivated");
        return ResponseEntity.ok(body);
    }

    /**
     * Student: get all my active purchases (My Courses page).
     * GET /api/purchases/student/{studentId}
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentPurchases(@PathVariable Long studentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "Purchases fetched");
        body.put("data", purchaseService.getStudentPurchases(studentId));
        return ResponseEntity.ok(body);
    }

    /**
     * Check if student has access to a course (used by frontend before showing content).
     * GET /api/purchases/check?studentId=1&courseId=3
     */
    @GetMapping("/check")
    public ResponseEntity<Map<String, Object>> checkAccess(
            @RequestParam Long studentId,
            @RequestParam Long courseId) {
        boolean has = purchaseService.hasAccessToCourse(studentId, courseId);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("hasAccess", has);
        return ResponseEntity.ok(body);
    }
}