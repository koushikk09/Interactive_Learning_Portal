package com.interactive_learning_portal.backend.feedback.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.FeedbackSubmitResponse;
import com.interactive_learning_portal.backend.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Feedback endpoints for students and parents.
 *
 * Uses @AuthenticationPrincipal to get the already-authenticated user — identical
 * to how DoubtController works. The userId comes from CustomUserDetails.getId()
 * which is already populated by JwtAuthenticationFilter — zero extra DB hit,
 * no JWT re-parsing.
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1. POST /api/feedback/test/{testId}
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/test/{testId}")
    public ResponseEntity<FeedbackSubmitResponse> submitTestFeedback(
            @PathVariable Long testId,
            @Valid @RequestBody FeedbackRequest.TestFeedbackRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(
                feedbackService.submitTestFeedback(userDetails.getId(), testId, request));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. POST /api/feedback/course/{courseId}
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/course/{courseId}")
    public ResponseEntity<FeedbackSubmitResponse> submitCourseFeedback(
            @PathVariable Long courseId,
            @Valid @RequestBody FeedbackRequest.CourseFeedbackRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(
                feedbackService.submitCourseFeedback(userDetails.getId(), courseId, request));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. POST /api/feedback/application  (multipart)
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping(value = "/application", consumes = "multipart/form-data")
    public ResponseEntity<FeedbackSubmitResponse> submitApplicationFeedback(
            @Valid @RequestPart("data") FeedbackRequest.ApplicationFeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(
                feedbackService.submitApplicationFeedback(userDetails.getId(), request, files));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. POST /api/feedback/parent  (multipart)
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping(value = "/parent", consumes = "multipart/form-data")
    public ResponseEntity<FeedbackSubmitResponse> submitParentFeedback(
            @Valid @RequestPart("data") FeedbackRequest.ParentFeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(
                feedbackService.submitParentFeedback(userDetails.getId(), request, files));
    }
}