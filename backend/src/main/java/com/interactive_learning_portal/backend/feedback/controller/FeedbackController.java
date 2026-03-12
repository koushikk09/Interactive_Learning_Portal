package com.interactive_learning_portal.backend.feedback.controller;

import com.interactive_learning_portal.backend.feedback.dto.*;
import com.interactive_learning_portal.backend.feedback.enums.*;
import com.interactive_learning_portal.backend.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST Controller for the Feedback Module.
 *
 * POST  /api/feedback                        → submit any feedback type (multipart)
 * GET   /api/feedback/my                     → my feedback history
 * PATCH /api/feedback/{id}/read              → mark as read
 * GET   /api/feedback/my/unread-count        → unread count
 * GET   /api/feedback/{id}                   → single feedback (admin)
 * GET   /api/feedback/admin/all              → all feedback paged (admin)
 * GET   /api/feedback/admin/filter           → filtered feedback (admin)
 * PATCH /api/feedback/admin/{id}/status      → update status (admin)
 * GET   /api/feedback/admin/analytics        → counts & breakdown (admin)
 */
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    // ═══════════════════════════════════════════════════════════════════════════
    //  SUBMIT – ALL TYPES (single endpoint)
    //  POST /api/feedback
    //
    //  multipart/form-data:
    //    "data"  → JSON FeedbackRequest  (set feedbackType to COURSE/TEST/PARENT/APPLICATION)
    //    "files" → (optional) attachments — used only for PARENT and APPLICATION
    // ═══════════════════════════════════════════════════════════════════════════

    // Replace the single @PostMapping with these two:

    // For COURSE and TEST (no files, plain JSON)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedbackJson(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody FeedbackRequest request) {

        Long userId = extractUserId(userDetails);
        String role = extractRole(userDetails);
        FeedbackResponse response = feedbackService.submitFeedback(userId, role, request, null);
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted successfully.", response));
    }

    // For PARENT and APPLICATION (with optional files, multipart)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedbackMultipart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestPart("data") @Valid FeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {

        Long userId = extractUserId(userDetails);
        String role = extractRole(userDetails);
        FeedbackResponse response = feedbackService.submitFeedback(userId, role, request, files);
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted successfully.", response));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MY FEEDBACK HISTORY
    //  GET /api/feedback/my
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<FeedbackResponse>>> getMyFeedback(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success("Feedback retrieved.",
                feedbackService.getMyFeedback(extractUserId(userDetails))));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MARK AS READ
    //  PATCH /api/feedback/{id}/read
    // ═══════════════════════════════════════════════════════════════════════════

    @PatchMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackResponse>> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success("Marked as read.",
                feedbackService.markAsRead(id, extractUserId(userDetails))));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UNREAD COUNT
    //  GET /api/feedback/my/unread-count
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/my/unread-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success("Unread count.",
                feedbackService.countUnread(extractUserId(userDetails))));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN – SINGLE FEEDBACK DETAIL
    //  GET /api/feedback/{id}
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> getFeedbackById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Feedback found.",
                feedbackService.getFeedbackById(id)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN – ALL FEEDBACK (paged)
    //  GET /api/feedback/admin/all?page=0&size=20&sort=createdAt,desc
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<FeedbackResponse>>> getAllFeedback(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.success("All feedback.",
                feedbackService.getAllFeedback(pageable)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN – FILTER
    //  GET /api/feedback/admin/filter?type=APPLICATION&status=UNDER_REVIEW&severity=HIGH&userId=5
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/admin/filter")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<FeedbackResponse>>> filterFeedback(
            @RequestParam(required = false) FeedbackType type,
            @RequestParam(required = false) FeedbackAdminStatus status,
            @RequestParam(required = false) FeedbackSeverity severity,
            @RequestParam(required = false) Long userId,
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.success("Filtered feedback.",
                feedbackService.filterFeedback(type, status, severity, userId, pageable)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN – UPDATE STATUS
    //  PATCH /api/feedback/admin/{id}/status
    // ═══════════════════════════════════════════════════════════════════════════

    @PatchMapping("/admin/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AdminStatusUpdateRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Status updated.",
                feedbackService.updateFeedbackStatus(id, extractUserId(userDetails), request)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN – ANALYTICS
    //  GET /api/feedback/admin/analytics
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/admin/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeedbackAnalyticsResponse>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.success("Analytics.",
                feedbackService.getAnalytics()));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    private Long extractUserId(UserDetails userDetails) {
        return ((com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails) userDetails).getId();
    }

    private String extractRole(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("STUDENT");
    }
}