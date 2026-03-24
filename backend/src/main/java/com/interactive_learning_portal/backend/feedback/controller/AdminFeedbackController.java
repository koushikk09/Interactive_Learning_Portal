/** Author name: Emireddy roshini. This file has admin filtering api's
 * Admin-only endpoints for viewing and managing feedback.
 *
 * Routes: /api/admin/feedback/**
 * Admin does NOT create feedback — only reads, filters, and updates status.
 */
package com.interactive_learning_portal.backend.feedback.controller;

import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.AdminFeedbackResponse;
import com.interactive_learning_portal.backend.feedback.enums.*;
import com.interactive_learning_portal.backend.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/admin/feedback")
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    public AdminFeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/admin/feedback
    // All optional query params: type, source, status, severity
    //
    // Examples:
    //   GET /api/admin/feedback
    //   GET /api/admin/feedback?type=APPLICATION&status=OPEN
    //   GET /api/admin/feedback?type=TEST&source=STUDENT&severity=HIGH
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<AdminFeedbackResponse>> getAllFeedbacks(
            @RequestParam(required = false) FeedbackType     type,
            @RequestParam(required = false) FeedbackSource   source,
            @RequestParam(required = false) FeedbackStatus   status,
            @RequestParam(required = false) FeedbackSeverity severity
    ) {
        List<AdminFeedbackResponse> results =
                feedbackService.getAdminFeedbacks(type, source, status, severity);
        return ResponseEntity.ok(results);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/admin/feedback/{id}
    // Single feedback detail
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<AdminFeedbackResponse> getFeedbackById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getAdminFeedbackById(id));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATCH /api/admin/feedback/{id}/status
    // Admin marks as OPEN | IN_PROGRESS | RESOLVED | REJECTED
    // ─────────────────────────────────────────────────────────────────────────

    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminFeedbackResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRequest.UpdateStatusRequest request
    ) {
        return ResponseEntity.ok(feedbackService.updateFeedbackStatus(id, request));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/admin/feedback/test/{testId}
    // All feedback for a specific test — admin analytics
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping("/test/{testId}")
    public ResponseEntity<List<AdminFeedbackResponse>> getFeedbackByTest(
            @PathVariable Long testId
    ) {
        return ResponseEntity.ok(feedbackService.getFeedbackByTest(testId));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/admin/feedback/course/{courseId}
    // All feedback for a specific course — admin analytics
    // ─────────────────────────────────────────────────────────────────────────

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<AdminFeedbackResponse>> getFeedbackByCourse(
            @PathVariable Long courseId
    ) {
        return ResponseEntity.ok(feedbackService.getFeedbackByCourse(courseId));
    }
}