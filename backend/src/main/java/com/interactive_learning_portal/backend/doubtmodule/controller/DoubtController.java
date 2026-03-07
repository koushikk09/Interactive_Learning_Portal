package com.interactive_learning_portal.backend.doubtmodule.controller;

import com.interactive_learning_portal.backend.doubtmodule.dto.*;
import com.interactive_learning_portal.backend.doubtmodule.service.DoubtService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doubts")
@RequiredArgsConstructor
public class DoubtController {

    private final DoubtService doubtService;

    // ── STUDENT: Get subjects accessible for doubt-posting ─────────────────
    // GET /api/doubts/student/{studentId}/accessible-subjects
    @GetMapping("/student/{studentId}/accessible-subjects")
    public ResponseEntity<Map<String, Object>> getAccessibleSubjects(@PathVariable Long studentId) {
        List<StudentSubjectDTO> subjects = doubtService.getAccessibleSubjectsForStudent(studentId);
        return ok("Subjects fetched", subjects);
    }

    // ── STUDENT: Post a new doubt ───────────────────────────────────────────
    // POST /api/doubts
    @PostMapping
    public ResponseEntity<Map<String, Object>> postDoubt(@RequestBody DoubtRequestDTO req) {
        DoubtResponseDTO dto = doubtService.postDoubt(req);
        return ResponseEntity.status(201).body(success("Doubt posted successfully", dto));
    }

    // ── STUDENT: Upload an attachment to a doubt ────────────────────────────
    // POST /api/doubts/files/upload  (multipart: file + doubtId)
    @PostMapping("/files/upload")
    public ResponseEntity<Map<String, Object>> uploadAttachment(
            @RequestParam("file")    MultipartFile file,
            @RequestParam("doubtId") Long doubtId) throws IOException {
        Map<String, Object> result = doubtService.uploadAttachment(doubtId, file);
        return ok("File uploaded and linked to doubt", result);
    }

    // ── STUDENT: My doubts (all) ────────────────────────────────────────────
    // GET /api/doubts/student/{studentId}
    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getMyDoubts(@PathVariable Long studentId) {
        return ok("Doubts fetched", doubtService.getMyDoubts(studentId));
    }

    // ── STUDENT: My doubts filtered by subject name ─────────────────────────
    // GET /api/doubts/student/{studentId}/subject?name=Physics
    @GetMapping("/student/{studentId}/subject")
    public ResponseEntity<Map<String, Object>> getMyDoubtsBySubject(
            @PathVariable Long studentId,
            @RequestParam("name") String subjectName) {
        return ok("Doubts fetched", doubtService.getMyDoubtsBySubjectName(studentId, subjectName));
    }

    // ── STUDENT: Unread badge count ─────────────────────────────────────────
    // GET /api/doubts/student/{studentId}/unread-count
    @GetMapping("/student/{studentId}/unread-count")
    public ResponseEntity<Map<String, Object>> getUnreadCount(@PathVariable Long studentId) {
        return ok("Unread count", doubtService.getUnreadCount(studentId));
    }

    // ── STUDENT/TEACHER: Doubt detail (marks teacher replies as read) ───────
    // GET /api/doubts/{doubtId}
    @GetMapping("/{doubtId}")
    public ResponseEntity<Map<String, Object>> getDoubtDetail(@PathVariable Long doubtId) {
        return ok("Doubt fetched", doubtService.getDoubtDetail(doubtId));
    }

    // ── STUDENT: Mark doubt as resolved ─────────────────────────────────────
    // PUT /api/doubts/{doubtId}/resolve
    @PutMapping("/{doubtId}/resolve")
    public ResponseEntity<Map<String, Object>> resolveDoubt(@PathVariable Long doubtId) {
        return ok("Doubt marked as resolved", doubtService.resolveDoubt(doubtId));
    }

    // ── STUDENT: Rate a teacher response ────────────────────────────────────
    // PUT /api/doubts/responses/{responseId}/helpful?isHelpful=true
    @PutMapping("/responses/{responseId}/helpful")
    public ResponseEntity<Map<String, Object>> rateResponse(
            @PathVariable Long responseId,
            @RequestParam boolean isHelpful) {
        doubtService.rateResponse(responseId, isHelpful);
        return ok("Response rated", null);
    }

    // ── STUDENT/TEACHER: Post a reply ───────────────────────────────────────
    // POST /api/doubts/responses   (multipart: JSON fields + optional files[])
    @PostMapping(value = "/responses", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> postReply(
            @RequestParam("doubtId")       Long doubtId,
            @RequestParam("responderId")   Long responderId,
            @RequestParam("responderRole") String responderRole,
            @RequestParam("responseText")  String responseText,
            @RequestParam(value = "relatedVideoId", required = false) Long relatedVideoId,
            @RequestParam(value = "files",  required = false) List<MultipartFile> files) throws IOException {

        ReplyRequestDTO req = new ReplyRequestDTO();
        req.setDoubtId(doubtId);
        req.setResponderId(responderId);
        req.setResponderRole(responderRole);
        req.setResponseText(responseText);
        req.setRelatedVideoId(relatedVideoId);

        DoubtResponseDTO.ResponseThreadDTO dto = doubtService.postReply(req, files);
        return ResponseEntity.status(201).body(success("Response posted", dto));
    }

    // ── TEACHER: Doubts in a subject (optionally filtered by status) ────────
    // GET /api/doubts/subject?name=Physics&status=OPEN
    @GetMapping("/subject")
    public ResponseEntity<Map<String, Object>> getDoubtsBySubjectForTeacher(
            @RequestParam("name")                String subjectName,
            @RequestParam(value = "status", required = false) String status) {
        return ok("Doubts fetched", doubtService.getDoubtsBySubjectForTeacher(subjectName, status));
    }

    // ── TEACHER: Student list in a subject ──────────────────────────────────
    // GET /api/doubts/subject/students?name=Physics
    @GetMapping("/subject/students")
    public ResponseEntity<Map<String, Object>> getStudentSummary(@RequestParam("name") String subjectName) {
        return ok("Students fetched", doubtService.getStudentSummaryForSubject(subjectName));
    }

    // ── TEACHER: Specific student's doubts in a subject ─────────────────────
    // GET /api/doubts/subject/student/{studentId}?name=Physics
    @GetMapping("/subject/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentDoubtsBySubject(
            @PathVariable Long studentId,
            @RequestParam("name") String subjectName) {
        return ok("Doubts fetched",
                doubtService.getStudentDoubtsBySubjectForTeacher(studentId, subjectName));
    }

    // ── FILE DOWNLOAD ────────────────────────────────────────────────────────
    // GET /api/doubts/files/download/{filename}
    @GetMapping("/files/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) throws MalformedURLException {
        Path filePath = Paths.get("uploads").resolve(filename);
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────

    private ResponseEntity<Map<String, Object>> ok(String message, Object data) {
        return ResponseEntity.ok(success(message, data));
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", message);
        body.put("data", data);
        return body;
    }
}