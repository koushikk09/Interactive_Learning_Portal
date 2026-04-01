package com.interactive_learning_portal.backend.feedback.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.*;
import com.interactive_learning_portal.backend.feedback.enums.*;
import com.interactive_learning_portal.backend.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // Student endpoints
    @PostMapping("/test/{testId}")
    public ResponseEntity<FeedbackSubmitResponse> submitTestFeedback(
            @PathVariable Long testId,
            @Valid @RequestBody FeedbackRequest.TestFeedbackRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                feedbackService.submitTestFeedback(userDetails.getId(), testId, request));
    }

    @PostMapping("/course/{courseId}")
    public ResponseEntity<FeedbackSubmitResponse> submitCourseFeedback(
            @PathVariable Long courseId,
            @Valid @RequestBody FeedbackRequest.CourseFeedbackRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                feedbackService.submitCourseFeedback(userDetails.getId(), courseId, request));
    }

    @PostMapping(value = "/student-app", consumes = "multipart/form-data")
    public ResponseEntity<FeedbackSubmitResponse> submitStudentAppFeedback(
            @Valid @RequestPart("data") FeedbackRequest.StudentAppFeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                feedbackService.submitStudentAppFeedback(userDetails.getId(), request, files));
    }

    @GetMapping("/my-history")
    public ResponseEntity<List<FeedbackHistoryResponse>> getMyFeedbackHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                feedbackService.getStudentFeedbackHistory(userDetails.getId()));
    }

    // Parent endpoints
    @PostMapping(value = "/parent-app", consumes = "multipart/form-data")
    public ResponseEntity<FeedbackSubmitResponse> submitParentAppFeedback(
            @Valid @RequestPart("data") FeedbackRequest.ParentAppFeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                feedbackService.submitParentAppFeedback(userDetails.getId(), request, files));
    }

    @GetMapping("/parent/my-history")
    public ResponseEntity<List<FeedbackHistoryResponse>> getParentFeedbackHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                feedbackService.getParentFeedbackHistory(userDetails.getId()));
    }
}