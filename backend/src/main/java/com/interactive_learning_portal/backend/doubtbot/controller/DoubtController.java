/** Emireddy Roshini - Doubt Clarification module (last updated : 15-03-2026)
 * DoubtController handles all REST APIs related to the Doubt Management System.
 *
 * This controller supports two main roles:
 *
 * 1. STUDENT FEATURES:
 *    - Create a new doubt.
 *    - Upload attachments (images/files) to a doubt (with ownership validation).
 *    - View a specific doubt by ID.
 *    - Mark a doubt as resolved.
 *    - Fetch all doubts created by the logged-in student.
 *    - Filter student doubts by subject ID or subject name.
 *    - Get accessible subjects for the student along with unread doubt counts.
 *    - Get subject dropdown data for UI selection.
 *
 * 2. TEACHER FEATURES:
 *    - Fetch distinct subject names assigned to the teacher.
 *    - Retrieve doubts by subject name or subject ID with optional status filtering (e.g., OPEN, RESOLVED).
 *    - Get list of students associated with a particular subject.
 *
 * SECURITY & VALIDATION:
 *    - Uses authenticated user details via Spring Security (@AuthenticationPrincipal).
 *    - Ensures that students can only modify or upload attachments to their own doubts.
 *    - Ownership validation is enforced before allowing attachment uploads.
 *
 * DESIGN NOTES:
 *    - Delegates business logic to DoubtService.
 *    - Uses StudentService to map authenticated users to student records.
 *    - Wraps all responses in a standard ApiResponse format for consistency.
 *
 * ENDPOINT BASE PATH:
 *    /api/doubts
 */
package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/doubts")
@RequiredArgsConstructor
public class DoubtController {

    private final DoubtService doubtService;
    private final StudentService studentService;

    // ─────────────────────────────────────────────────────────────
    // STUDENT ENDPOINTS
    // ─────────────────────────────────────────────────────────────

    // POST /api/doubts
    @PostMapping
    public ResponseEntity<ApiResponse<DoubtDTO>> createDoubt(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody CreateDoubtRequest req) {

        req.setStudentId(resolveStudentId(userDetails));
        return ResponseEntity.ok(ApiResponse.ok(doubtService.createDoubt(req)));
    }

    /**
     * POST /api/doubts/{id}/attachments
     *
     * BUG FIX: Added ownership check.
     * Before this fix, any authenticated student could upload a file
     * to any doubt — even one belonging to someone else.
     * Now the request is rejected with 403 if the doubt does not belong
     * to the student making the request.
     */
    @PostMapping("/{id}/attachments")
    public ResponseEntity<ApiResponse<AttachmentDTO>> addAttachment(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        Long studentId = resolveStudentId(userDetails);
        doubtService.verifyDoubtOwnership(id, studentId);   // throws 403 if not owner

        return ResponseEntity.ok(ApiResponse.ok(doubtService.addAttachmentToDoubt(id, file)));
    }

    // GET /api/doubts/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoubtDTO>> getDoubt(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDoubtById(id)));
    }

    // PUT /api/doubts/{id}/resolve
    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<DoubtDTO>> resolveDoubt(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.resolveDoubt(id)));
    }

    // GET /api/doubts/my
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getMyDoubts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.ok(
                doubtService.getDoubtsByStudent(resolveStudentId(userDetails))));
    }

    // GET /api/doubts/my/subject/{subjectId}
    @GetMapping("/my/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getMyDoubtsBySubject(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long subjectId) {

        return ResponseEntity.ok(ApiResponse.ok(
                doubtService.getDoubtsByStudentAndSubject(resolveStudentId(userDetails), subjectId)));
    }

    // GET /api/doubts/my/subject-name/{name}
    @GetMapping("/my/subject-name/{name}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getMyDoubtsBySubjectName(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable String name) {

        return ResponseEntity.ok(ApiResponse.ok(
                doubtService.getDoubtsByStudentAndSubjectName(resolveStudentId(userDetails), name)));
    }

    // GET /api/doubts/my/accessible-subjects
    @GetMapping("/my/accessible-subjects")
    public ResponseEntity<ApiResponse<List<SubjectWithUnreadDTO>>> getMyAccessibleSubjects(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.ok(
                doubtService.getStudentAccessibleSubjectsWithUnread(resolveStudentId(userDetails))));
    }

    // GET /api/doubts/my/subject-dropdown
    @GetMapping("/my/subject-dropdown")
    public ResponseEntity<ApiResponse<List<SubjectDropdownDTO>>> getMySubjectDropdown(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.ok(
                doubtService.getStudentSubjectDropdown(resolveStudentId(userDetails))));
    }

    // ─────────────────────────────────────────────────────────────
    // TEACHER ENDPOINTS
    // ─────────────────────────────────────────────────────────────

    // GET /api/doubts/teacher/subjects
    @GetMapping("/teacher/subjects")
    public ResponseEntity<ApiResponse<List<String>>> getSubjectsForTeacher() {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDistinctSubjectNamesForTeacher()));
    }

    // GET /api/doubts/subject-name/{name}?status=OPEN
    @GetMapping("/subject-name/{name}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getDoubtsBySubjectName(
            @PathVariable String name,
            @RequestParam(required = false) Doubt.DoubtStatus status) {

        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDoubtsBySubjectName(name, status)));
    }

    // GET /api/doubts/subject/{subjectId}?status=OPEN
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getDoubtsBySubjectId(
            @PathVariable Long subjectId,
            @RequestParam(required = false) Doubt.DoubtStatus status) {

        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDoubtsBySubjectId(subjectId, status)));
    }

    // GET /api/doubts/subject-name/{name}/students
    @GetMapping("/subject-name/{name}/students")
    public ResponseEntity<ApiResponse<?>> getStudentsBySubject(@PathVariable String name) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getStudentsBySubjectName(name)));
    }

    // ─────────────────────────────────────────────────────────────
    // PRIVATE HELPER
    // ─────────────────────────────────────────────────────────────

    private Long resolveStudentId(CustomUserDetails userDetails) {
        return studentService.getStudentByUserId(userDetails.getId()).getId();
    }
}