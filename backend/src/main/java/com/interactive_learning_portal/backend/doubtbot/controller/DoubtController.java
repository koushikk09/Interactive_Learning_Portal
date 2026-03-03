package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doubts")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class DoubtController {

    private final DoubtService doubtService;

    // ── Create ────────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApiResponse<DoubtDTO>> createDoubt(
            @Valid @RequestBody CreateDoubtRequest request) {

        log.info("POST /api/doubts - Creating doubt for student: {}", request.getStudentId());
        try {
            DoubtDTO doubt = doubtService.createDoubt(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Doubt created successfully", doubt));
        } catch (Exception e) {
            log.error("Error creating doubt", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create doubt: " + e.getMessage()));
        }
    }

    // ── Read: student-scoped ──────────────────────────────────────────────────

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getStudentDoubts(
            @PathVariable Long studentId) {

        log.info("GET /api/doubts/student/{} - Fetching doubts", studentId);
        try {
            List<DoubtDTO> doubts = doubtService.getStudentDoubts(studentId);
            return ResponseEntity.ok(ApiResponse.success("Doubts fetched successfully", doubts));
        } catch (Exception e) {
            log.error("Error fetching student doubts", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch doubts: " + e.getMessage()));
        }
    }

    @GetMapping("/student/{studentId}/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getStudentDoubtsBySubject(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {

        log.info("GET /api/doubts/student/{}/subject/{}", studentId, subjectId);
        try {
            List<DoubtDTO> doubts = doubtService.getStudentDoubtsBySubject(studentId, subjectId);
            return ResponseEntity.ok(ApiResponse.success("Doubts fetched successfully", doubts));
        } catch (Exception e) {
            log.error("Error fetching student doubts by subject", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch doubts: " + e.getMessage()));
        }
    }

    @GetMapping("/student/{studentId}/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(
            @PathVariable Long studentId,
            @RequestParam(required = false) Long subjectId) {

        log.info("GET /api/doubts/student/{}/unread-count", studentId);
        try {
            Long count = doubtService.getUnreadCount(studentId, subjectId);
            return ResponseEntity.ok(ApiResponse.success("Unread count fetched", count));
        } catch (Exception e) {
            log.error("Error fetching unread count", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch unread count: " + e.getMessage()));
        }
    }

    // ── Read: single doubt ────────────────────────────────────────────────────

    @GetMapping("/{doubtId}")
    public ResponseEntity<ApiResponse<DoubtDTO>> getDoubtById(@PathVariable Long doubtId) {

        log.info("GET /api/doubts/{}", doubtId);
        try {
            DoubtDTO doubt = doubtService.getDoubtById(doubtId);
            return ResponseEntity.ok(ApiResponse.success("Doubt fetched successfully", doubt));
        } catch (Exception e) {
            log.error("Error fetching doubt details", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Doubt not found: " + e.getMessage()));
        }
    }

    // ── Read: subject-scoped (teacher view) ───────────────────────────────────

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<DoubtDTO>>> getDoubtsBySubject(
            @PathVariable Long subjectId,
            @RequestParam(required = false) String status) {

        log.info("GET /api/doubts/subject/{} status={}", subjectId, status);
        try {
            List<DoubtDTO> doubts = doubtService.getDoubtsBySubject(subjectId, status);
            return ResponseEntity.ok(ApiResponse.success("Doubts fetched successfully", doubts));
        } catch (Exception e) {
            log.error("Error fetching doubts by subject", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch doubts: " + e.getMessage()));
        }
    }

    @GetMapping("/subject/{subjectId}/students")
    public ResponseEntity<ApiResponse<List<StudentDoubtListDTO>>> getStudentsBySubject(
            @PathVariable Long subjectId) {

        log.info("GET /api/doubts/subject/{}/students", subjectId);
        try {
            List<StudentDoubtListDTO> students = doubtService.getStudentsBySubject(subjectId);
            return ResponseEntity.ok(ApiResponse.success("Students fetched successfully", students));
        } catch (Exception e) {
            log.error("Error fetching students by subject", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch students: " + e.getMessage()));
        }
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @PutMapping("/{doubtId}/resolve")
    public ResponseEntity<ApiResponse<DoubtDTO>> markAsResolved(@PathVariable Long doubtId) {

        log.info("PUT /api/doubts/{}/resolve", doubtId);
        try {
            DoubtDTO doubt = doubtService.markDoubtAsResolved(doubtId);
            return ResponseEntity.ok(ApiResponse.success("Doubt marked as resolved", doubt));
        } catch (Exception e) {
            log.error("Error marking doubt as resolved", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to resolve doubt: " + e.getMessage()));
        }
    }
}