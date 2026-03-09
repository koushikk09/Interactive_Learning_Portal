package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/doubts")
@RequiredArgsConstructor
public class DoubtController {

    private final DoubtService doubtService;

    // ─── Create doubt ──────────────────────────────────────────────────────
    // POST /api/doubts
    @PostMapping
    public ResponseEntity<ApiResponse<DoubtDTO>> createDoubt(@RequestBody CreateDoubtRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.createDoubt(req)));
    }

    // ─── Upload file to doubt question ─────────────────────────────────────
    // POST /api/doubts/{id}/attachments
    @PostMapping("/{id}/attachments")
    public ResponseEntity<ApiResponse<DoubtAttachmentDTO>> addAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.addAttachmentToDoubt(id, file)));
    }

    // ─── Get full doubt detail (marks responses read) ──────────────────────
    // GET /api/doubts/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoubtDTO>> getDoubt(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDoubtById(id)));
    }

    // ─── Resolve doubt ─────────────────────────────────────────────────────
    // PUT /api/doubts/{id}/resolve
    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<DoubtDTO>> resolveDoubt(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.resolveDoubt(id)));
    }

    // ═══════════════════════════════════════════════════════════
    // STUDENT ENDPOINTS
    // ═══════════════════════════════════════════════════════════

    // GET /api/doubts/student/{studentId}
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getStudentDoubts(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDoubtsByStudent(studentId)));
    }

    // GET /api/doubts/student/{studentId}/subject/{subjectId}
    @GetMapping("/student/{studentId}/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getStudentDoubtsBySubject(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDoubtsByStudentAndSubject(studentId, subjectId)));
    }

    // GET /api/doubts/student/{studentId}/subject-name/{name}
    // Groups JEE Maths + EAMCET Maths under one "Mathematics" click
    @GetMapping("/student/{studentId}/subject-name/{name}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getStudentDoubtsBySubjectName(
            @PathVariable Long studentId,
            @PathVariable String name) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDoubtsByStudentAndSubjectName(studentId, name)));
    }

    // GET /api/doubts/student/{studentId}/accessible-subjects
    // Returns subject list with unread badge counts for sidebar
    @GetMapping("/student/{studentId}/accessible-subjects")
    public ResponseEntity<ApiResponse<List<SubjectWithUnreadDTO>>> getAccessibleSubjects(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getStudentAccessibleSubjectsWithUnread(studentId)));
    }

    // ═══════════════════════════════════════════════════════════
    // TEACHER ENDPOINTS
    // ═══════════════════════════════════════════════════════════

    // GET /api/doubts/teacher/subjects
    // Distinct subject names for teacher sidebar
    @GetMapping("/teacher/subjects")
    public ResponseEntity<ApiResponse<List<String>>> getSubjectsForTeacher() {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getDistinctSubjectNamesForTeacher()));
    }

    // GET /api/doubts/subject-name/{name}?status=OPEN
    // Teacher: all doubts by subject name across all exams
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
    // Teacher panel: list of students who posted doubts in this subject
    @GetMapping("/subject-name/{name}/students")
    public ResponseEntity<ApiResponse<?>> getStudentsBySubject(@PathVariable String name) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.getStudentsBySubjectName(name)));
    }
}