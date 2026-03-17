package com.interactive_learning_portal.backend.feedback.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST Controller for the Feedback Module.
 *
 * Authentication: every endpoint reads the caller's identity from the JWT token
 * via Spring Security's SecurityContext (@AuthenticationPrincipal).
 * The frontend interceptor sends  Authorization: Bearer <token>  on every request.
 * The backend JwtAuthenticationFilter validates the token and populates the
 * SecurityContext before this controller is reached — so there is never a 403
 * caused by a missing/wrong userId in the request body.
 *
 * POST   /api/feedback                       → submit feedback (JSON)
 * POST   /api/feedback                       → submit feedback (multipart, with files)
 * GET    /api/feedback/my                    → caller's feedback history
 * PATCH  /api/feedback/{id}/read             → mark as read
 * GET    /api/feedback/my/unread-count       → unread count for caller
 * GET    /api/feedback/{id}                  → single feedback detail (ADMIN only)
 * GET    /api/feedback/admin/all             → all feedback paged (ADMIN only)
 * GET    /api/feedback/admin/filter          → filtered feedback (ADMIN only)
 * PATCH  /api/feedback/admin/{id}/status     → update status (ADMIN only)
 * GET    /api/feedback/admin/analytics       → counts & breakdown (ADMIN only)
 */
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    // ═══════════════════════════════════════════════════════════════════════════
    //  SUBMIT – plain JSON (COURSE / TEST feedback — no file uploads)
    //  POST /api/feedback
    //  Content-Type: application/json
    // ═══════════════════════════════════════════════════════════════════════════

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedbackJson(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody FeedbackRequest request) {

        // userId and role come entirely from the validated JWT — never from the request body
        FeedbackResponse response = feedbackService.submitFeedback(
                principal.getId(),
                extractRole(principal),
                request,
                null
        );
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted successfully.", response));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SUBMIT – multipart (PARENT / APPLICATION feedback — optional file uploads)
    //  POST /api/feedback
    //  Content-Type: multipart/form-data
    //    "data"  → FeedbackRequest JSON part
    //    "files" → (optional) List<MultipartFile>
    // ═══════════════════════════════════════════════════════════════════════════

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedbackMultipart(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestPart("data") @Valid FeedbackRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {

        FeedbackResponse response = feedbackService.submitFeedback(
                principal.getId(),
                extractRole(principal),
                request,
                files
        );
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted successfully.", response));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MY FEEDBACK HISTORY — returns only the caller's own feedback
    //  GET /api/feedback/my
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<FeedbackResponse>>> getMyFeedback(
            @AuthenticationPrincipal CustomUserDetails principal) {

        return ResponseEntity.ok(ApiResponse.success("Feedback retrieved.",
                feedbackService.getMyFeedback(principal.getId())));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MARK AS READ
    //  PATCH /api/feedback/{id}/read
    // ═══════════════════════════════════════════════════════════════════════════

    @PatchMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackResponse>> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal) {

        // Service checks ownership: only the submitter can mark their own feedback as read
        return ResponseEntity.ok(ApiResponse.success("Marked as read.",
                feedbackService.markAsRead(id, principal.getId())));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UNREAD COUNT
    //  GET /api/feedback/my/unread-count
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/my/unread-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(
            @AuthenticationPrincipal CustomUserDetails principal) {

        return ResponseEntity.ok(ApiResponse.success("Unread count.",
                feedbackService.countUnread(principal.getId())));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN — SINGLE FEEDBACK DETAIL
    //  GET /api/feedback/{id}
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> getFeedbackById(
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Feedback found.",
                feedbackService.getFeedbackById(id)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN — ALL FEEDBACK (paged)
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
    //  ADMIN — FILTER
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
    //  ADMIN — UPDATE STATUS
    //  PATCH /api/feedback/admin/{id}/status
    // ═══════════════════════════════════════════════════════════════════════════

    @PatchMapping("/admin/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody AdminStatusUpdateRequest request) {

        // adminUserId is taken from the token — not from a path variable or request body
        return ResponseEntity.ok(ApiResponse.success("Status updated.",
                feedbackService.updateFeedbackStatus(id, principal.getId(), request)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN — ANALYTICS
    //  GET /api/feedback/admin/analytics
    // ═══════════════════════════════════════════════════════════════════════════

    @GetMapping("/admin/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeedbackAnalyticsResponse>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.success("Analytics.",
                feedbackService.getAnalytics()));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Extracts the role string (e.g. "STUDENT", "TEACHER", "PARENT", "ADMIN")
     * from the granted authorities stored in the CustomUserDetails.
     * The JwtAuthenticationFilter loaded these from the DB when it validated the token.
     */
    private String extractRole(CustomUserDetails principal) {
        return principal.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("STUDENT");
    }
}
