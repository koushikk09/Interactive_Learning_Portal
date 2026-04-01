package com.interactive_learning_portal.backend.feedback.controller;

import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.*;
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

    @GetMapping
    public ResponseEntity<List<AdminFeedbackResponse>> getAllFeedbacks(
            @RequestParam(required = false) FeedbackType type,
            @RequestParam(required = false) FeedbackCategory category,
            @RequestParam(required = false) FeedbackStatus status,
            @RequestParam(required = false) FeedbackSeverity severity) {
        return ResponseEntity.ok(
                feedbackService.getAdminFeedbacks(type, category, status, severity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminFeedbackResponse> getFeedbackById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getAdminFeedbackById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminFeedbackResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRequest.UpdateStatusRequest request) {
        return ResponseEntity.ok(feedbackService.updateFeedbackStatus(id, request));
    }

    // Filter options
    @GetMapping("/filter-options/courses")
    public ResponseEntity<List<ReferenceNameDto>> getCourseFilterOptions() {
        return ResponseEntity.ok(feedbackService.getDistinctCourseReferences());
    }

    @GetMapping("/filter-options/tests")
    public ResponseEntity<List<ReferenceNameDto>> getTestFilterOptions() {
        return ResponseEntity.ok(feedbackService.getDistinctTestReferences());
    }

    // Filter by specific course
    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<AdminFeedbackResponse>> getFeedbackByCourse(
            @PathVariable Long courseId,
            @RequestParam(required = false) FeedbackCategory category) {
        return ResponseEntity.ok(
                feedbackService.getFeedbackByCourseReference(courseId, category));
    }

    // Filter by specific test
    @GetMapping("/by-test/{testId}")
    public ResponseEntity<List<AdminFeedbackResponse>> getFeedbackByTest(
            @PathVariable Long testId) {
        return ResponseEntity.ok(
                feedbackService.getFeedbackByTestReference(testId));
    }
}