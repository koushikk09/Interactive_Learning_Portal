/** Author name : Roshini Emireddy
 * Endpoints used by students and parents to submit feedback.
 *
 * All routes are under /api/feedback and require a valid JWT.
 * The userId is always extracted from the JWT — never trusted from the request body.
 */
package com.interactive_learning_portal.backend.feedback.controller;

import com.interactive_learning_portal.backend.config.JwtUtil;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.FeedbackSubmitResponse;
import com.interactive_learning_portal.backend.feedback.service.FeedbackService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final JwtUtil jwtUtil;

    public FeedbackController(FeedbackService feedbackService, JwtUtil jwtUtil) {
        this.feedbackService = feedbackService;
        this.jwtUtil = jwtUtil;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1.  POST /api/feedback/test/{testId}
    //     Student submits feedback right after completing a test.
    //     Access control is already enforced by the test module (purchase-gated).
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/test/{testId}")
    public ResponseEntity<FeedbackSubmitResponse> submitTestFeedback(
            @PathVariable Long testId,
            @Valid @RequestBody FeedbackRequest.TestFeedbackRequest request,
            HttpServletRequest httpRequest
    ) {
        Long userId = extractUserId(httpRequest);
        FeedbackSubmitResponse response = feedbackService.submitTestFeedback(userId, testId, request);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2.  POST /api/feedback/course/{courseId}
    //     Student submits feedback from My Courses → course overview.
    //     Course is in My Courses only because it was purchased — no extra check.
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/course/{courseId}")
    public ResponseEntity<FeedbackSubmitResponse> submitCourseFeedback(
            @PathVariable Long courseId,
            @Valid @RequestBody FeedbackRequest.CourseFeedbackRequest request,
            HttpServletRequest httpRequest
    ) {
        Long userId = extractUserId(httpRequest);
        FeedbackSubmitResponse response = feedbackService.submitCourseFeedback(userId, courseId, request);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3.  POST /api/feedback/application
    //     Any authenticated user (student / teacher / parent) via sidebar.
    //     Accepts optional multipart file attachments.
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping(value = "/application", consumes = {"multipart/form-data"})
    public ResponseEntity<FeedbackSubmitResponse> submitApplicationFeedback(
            @Valid @RequestPart("data") FeedbackRequest.ApplicationFeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            HttpServletRequest httpRequest
    ) {
        Long userId = extractUserId(httpRequest);
        FeedbackSubmitResponse response = feedbackService.submitApplicationFeedback(userId, request, files);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4.  POST /api/feedback/parent
    //     Parent submits feedback. The child (studentId) must be linked and enrolled.
    //     Accepts optional multipart file attachments.
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping(value = "/parent", consumes = {"multipart/form-data"})
    public ResponseEntity<FeedbackSubmitResponse> submitParentFeedback(
            @Valid @RequestPart("data") FeedbackRequest.ParentFeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            HttpServletRequest httpRequest
    ) {
        Long userId = extractUserId(httpRequest);
        FeedbackSubmitResponse response =
                feedbackService.submitParentFeedback(userId, request, files);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Utility — extract userId from Authorization header
    // ─────────────────────────────────────────────────────────────────────────

    private Long extractUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7); // strip "Bearer "
        return jwtUtil.extractUserId(token);
    }
}