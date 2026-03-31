package com.interactive_learning_portal.backend.performanceanalytics.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.authnotes.service.ParentService;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2.*;
import com.interactive_learning_portal.backend.performanceanalytics.service.ParentAnalyticsService;
import com.interactive_learning_portal.backend.performanceanalytics.service.StudentAnalyticsService;
import com.interactive_learning_portal.backend.performanceanalytics.service.SubjectAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller for Dashboard 2 — Student Overall Analytics.
 * Student endpoints extract studentId from JWT directly.
 * Parent endpoints take studentId as param and validate
 * parent-child link before returning any data.
 * Same response structure for both roles.
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class StudentAnalyticsController {

    private final StudentAnalyticsService studentAnalyticsService;
    private final SubjectAnalyticsService subjectAnalyticsService;
    private final ParentAnalyticsService parentAnalyticsService;
    private final StudentService studentService;
    private final ParentService parentService;

    // ─────────────────────────────────────────────────────────────
    // STUDENT ENDPOINTS
    // ─────────────────────────────────────────────────────────────

    // GET /api/analytics/student/enrollments
    // Called once on page load — returns courses + defaultCourseId
    @GetMapping("/student/enrollments")
    public ResponseEntity<EnrollmentsResponseDTO> getEnrollments(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long studentId = resolveStudentId(userDetails);
        String studentName = userDetails.getUsername();
        return ResponseEntity.ok(
                studentAnalyticsService.getEnrollments(studentId, studentName));
    }

    // GET /api/analytics/student/overall?courseId=5&last=5
    // GET /api/analytics/student/overall?courseId=5&last=5&subjectId=1
    // Main dashboard — called after enrollment selected
    // subjectId optional — when subject tab clicked
    @GetMapping("/student/overall")
    public ResponseEntity<StudentOverallResponse> getOverall(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam Long courseId,
            @RequestParam(defaultValue = "5") int last,
            @RequestParam(required = false) Long subjectId) {

        Long studentId = resolveStudentId(userDetails);
        String studentName = resolveStudentName(userDetails);
        return ResponseEntity.ok(
                studentAnalyticsService.getOverallAnalytics(
                        studentId, studentName, courseId, subjectId, last));
    }

    // ─────────────────────────────────────────────────────────────
    // PARENT ENDPOINTS
    // ─────────────────────────────────────────────────────────────

    // GET /api/analytics/parent/children
    // Called once when parent opens dashboard
    // Returns children list + defaultStudentId
    @GetMapping("/parent/children")
    public ResponseEntity<ChildrenResponseDTO> getChildren(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long parentId = resolveParentId(userDetails);
        return ResponseEntity.ok(
                parentAnalyticsService.getChildren(parentId));
    }

    // GET /api/analytics/parent/child/enrollments?studentId=2
    // Called after parent selects a child
    // Returns that child's courses + defaultCourseId
    @GetMapping("/parent/child/enrollments")
    public ResponseEntity<EnrollmentsResponseDTO> getChildEnrollments(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam Long studentId) {

        Long parentId = resolveParentId(userDetails);
        validateParentChildAccess(parentId, studentId);

        String studentName = studentService.getStudentById(studentId).getFullName();
        return ResponseEntity.ok(
                studentAnalyticsService.getEnrollments(studentId, studentName));
    }

    // GET /api/analytics/parent/child/overall?studentId=2&courseId=5&last=5
    // GET /api/analytics/parent/child/overall?studentId=2&courseId=5&last=5&subjectId=1
    // Same analytics as student but for parent viewing child
    @GetMapping("/parent/child/overall")
    public ResponseEntity<StudentOverallResponse> getChildOverall(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam(defaultValue = "5") int last,
            @RequestParam(required = false) Long subjectId) {

        Long parentId = resolveParentId(userDetails);
        validateParentChildAccess(parentId, studentId);

        String studentName = studentService.getStudentById(studentId).getFullName();
        return ResponseEntity.ok(
                studentAnalyticsService.getOverallAnalytics(
                        studentId, studentName, courseId, subjectId, last));
    }

    // ─────────────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────

    private Long resolveStudentId(CustomUserDetails userDetails) {
        try {
            return studentService.getStudentByUserId(userDetails.getId()).getId();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Student profile not found for this account");
        }
    }

    private String resolveStudentName(CustomUserDetails userDetails) {
        return userDetails.getUsername();
    }

    private Long resolveParentId(CustomUserDetails userDetails) {
        try {
            return parentService.getParentByUserId(userDetails.getId()).getId();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Parent profile not found for this account");
        }
    }

    private void validateParentChildAccess(Long parentId, Long studentId) {
        boolean linked = parentAnalyticsService.isParentOfStudent(parentId, studentId);
        if (!linked) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN,
                    "Access denied — not linked to this student");
        }
    }
}
