package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtResponseService;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/doubts")
@RequiredArgsConstructor
public class DoubtController {

    private final DoubtService         doubtService;
    private final DoubtResponseService responseService;
    private final StudentService       studentService;
    private final TeacherService       teacherService;

    // ── STUDENT: enrolled courses dropdown ───────────────────────
    @GetMapping("/student/courses")
    public ResponseEntity<ApiResponse<List<CourseDropdownDTO>>> getStudentCourses(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ok(doubtService.getEnrolledCoursesForStudent(resolveStudentId(userDetails)));
    }

    // ── STUDENT: subjects for selected course ────────────────────
    @GetMapping("/student/courses/{courseId}/subjects")
    public ResponseEntity<ApiResponse<List<SubjectDropdownDTO>>> getStudentSubjects(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long courseId) {
        return ok(doubtService.getSubjectsForStudentCourse(resolveStudentId(userDetails), courseId));
    }

    // ── STUDENT: list doubts  GET ?courseId=&subjectId=&status= ──
    @GetMapping("/student/doubts")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getStudentDoubts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam Long courseId,
            @RequestParam Long subjectId,
            @RequestParam(required = false) Doubt.DoubtStatus status) {
        return ok(doubtService.getStudentDoubtsBySubject(
                resolveStudentId(userDetails), courseId, subjectId, status));
    }

    // ── STUDENT: create doubt ────────────────────────────────────
    @PostMapping
    public ResponseEntity<ApiResponse<DoubtDTO>> createDoubt(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody CreateDoubtRequest req) {
        req.setStudentId(resolveStudentId(userDetails));
        return ok(doubtService.createDoubt(req));
    }

    // ── STUDENT: upload attachment to doubt (ownership enforced) ─
    @PostMapping("/{id}/attachments")
    public ResponseEntity<ApiResponse<AttachmentDTO>> addDoubtAttachment(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        doubtService.verifyDoubtOwnership(id, resolveStudentId(userDetails));
        return ok(doubtService.addAttachmentToDoubt(id, file));
    }

    // ── SHARED: single doubt detail (marks teacher responses read) ─
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoubtDTO>> getDoubt(@PathVariable Long id) {
        return ok(doubtService.getDoubtById(id));
    }

    // ── STUDENT: resolve doubt ───────────────────────────────────
    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<DoubtDTO>> resolveDoubt(@PathVariable Long id) {
        return ok(doubtService.resolveDoubt(id));
    }

    // ── TEACHER: assigned courses dropdown ───────────────────────
    @GetMapping("/teacher/courses")
    public ResponseEntity<ApiResponse<List<CourseDropdownDTO>>> getTeacherCourses(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ok(doubtService.getAssignedCoursesForTeacher(resolveTeacherId(userDetails)));
    }

    // ── TEACHER: subjects for selected course ────────────────────
    @GetMapping("/teacher/courses/{courseId}/subjects")
    public ResponseEntity<ApiResponse<List<SubjectDropdownDTO>>> getTeacherSubjects(
            @PathVariable Long courseId) {
        return ok(doubtService.getSubjectsForTeacherCourse(courseId));
    }

    // ── TEACHER: list doubts  GET ?courseId=&subjectId=&status= ──
    @GetMapping("/teacher/doubts")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getTeacherDoubts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam Long courseId,
            @RequestParam Long subjectId,
            @RequestParam(required = false) Doubt.DoubtStatus status) {
        return ok(doubtService.getTeacherDoubtsBySubject(
                resolveTeacherId(userDetails), courseId, subjectId, status));
    }

    // ── SHARED: post a response ───────────────────────────────────
    /**
     * BUG FIX: previously always called getStudentByUserId regardless of role,
     * causing "Student not found" for teachers.
     * Now checks ROLE_TEACHER first and resolves teacherId from that branch.
     */
    @PostMapping("/responses")
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> createResponse(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody CreateDoubtResponseRequest req) {

        boolean isTeacher = userDetails.getAuthorities()
                .contains(new SimpleGrantedAuthority("TEACHER"));

        if (isTeacher) {
            req.setResponderId(resolveTeacherId(userDetails));
            req.setResponderRole(DoubtResponse.ResponderRole.TEACHER);
        } else {
            req.setResponderId(resolveStudentId(userDetails));
            req.setResponderRole(DoubtResponse.ResponderRole.STUDENT);
        }

        return ok(responseService.createResponse(req));
    }

    // ── SHARED: get all responses for a doubt ────────────────────
    @GetMapping("/responses/doubt/{doubtId}")
    public ResponseEntity<ApiResponse<List<DoubtResponseDTO>>> getResponses(
            @PathVariable Long doubtId) {
        return ok(responseService.getResponsesByDoubt(doubtId));
    }

    // ── SHARED: upload attachment to a response ──────────────────
    @PostMapping("/responses/{responseId}/attachments")
    public ResponseEntity<ApiResponse<AttachmentDTO>> addResponseAttachment(
            @PathVariable Long responseId,
            @RequestParam("file") MultipartFile file) {
        return ok(responseService.addAttachmentToResponse(responseId, file));
    }

    // ── SHARED: mark response helpful ────────────────────────────
    /**
     * BUG FIX: was @RequestParam — Spring requires it in the URL query string,
     * but Postman/frontend sends it as a JSON body.
     * Changed to @RequestBody with a tiny record so frontend sends:
     *   PUT /api/doubts/responses/{id}/helpful
     *   Body: { "isHelpful": true }
     */
    @PutMapping("/responses/{responseId}/helpful")
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> markHelpful(
            @PathVariable Long responseId,
            @RequestBody MarkHelpfulRequest body) {
        return ok(responseService.markHelpful(responseId, body.isHelpful()));
    }

    // ── private helpers ──────────────────────────────────────────

    private Long resolveStudentId(CustomUserDetails u) {
        return studentService.getStudentByUserId(u.getId()).getId();
    }

    private Long resolveTeacherId(CustomUserDetails u) {
        return teacherService.getTeacherByUserId(u.getId()).getId();
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    /** Request body for markHelpful — avoids MissingServletRequestParameterException */
    public record MarkHelpfulRequest(boolean isHelpful) {}
}