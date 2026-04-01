package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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

    private final DoubtService doubtService;
    private final StudentService studentService;
    private final TeacherService teacherService;

    // ═══════════════════════════════════════════════════════════
    // COURSE DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<List<CourseDropdownDTO>>> getCourses(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        boolean isTeacher = userDetails.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_TEACHER"));

        if (isTeacher) {
            Long teacherId = teacherService.getTeacherByUserId(userDetails.getId()).getId();
            return ResponseEntity.ok(ApiResponse.ok(doubtService.getTeacherCourses(teacherId)));
        } else {
            Long studentId = studentService.getStudentByUserId(userDetails.getId()).getId();
            return ResponseEntity.ok(ApiResponse.ok(doubtService.getStudentCourses(studentId)));
        }
    }

    // ═══════════════════════════════════════════════════════════
    // CREATE DOUBT
    // ═══════════════════════════════════════════════════════════

    @PostMapping
    public ResponseEntity<ApiResponse<DoubtDTO>> createDoubt(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody CreateDoubtRequest req) {

        Long studentId = studentService.getStudentByUserId(userDetails.getId()).getId();
        req.setStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.ok(doubtService.createDoubt(req)));
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<ApiResponse<AttachmentDTO>> addAttachment(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        // Verify ownership before adding attachment
        // Add validation logic here
        return ResponseEntity.ok(ApiResponse.ok(doubtService.addAttachmentToDoubt(id, file)));
    }

    // ═══════════════════════════════════════════════════════════
    // GET DOUBTS WITH FILTERS (Student/Teacher)
    // ═══════════════════════════════════════════════════════════

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<Page<DoubtDTO>>> searchDoubts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody DoubtSearchDTO searchDTO) {

        boolean isTeacher = userDetails.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_TEACHER"));

        Page<DoubtDTO> result;
        if (isTeacher) {
            Long teacherId = teacherService.getTeacherByUserId(userDetails.getId()).getId();
            result = doubtService.getTeacherDoubts(teacherId, searchDTO);
        } else {
            Long studentId = studentService.getStudentByUserId(userDetails.getId()).getId();
            result = doubtService.getStudentDoubts(studentId, searchDTO);
        }

        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    // ═══════════════════════════════════════════════════════════
    // LIVE SEARCH (Dynamic without Enter)
    // ═══════════════════════════════════════════════════════════

    @GetMapping("/live-search")
    public ResponseEntity<ApiResponse<List<DoubtSearchSuggestionDTO>>> liveSearch(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam String term) {

        boolean isTeacher = userDetails.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_TEACHER"));

        String role = isTeacher ? "TEACHER" : "STUDENT";
        List<DoubtSearchSuggestionDTO> results = doubtService.liveSearch(
                userDetails.getId(), role, term);

        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    // ═══════════════════════════════════════════════════════════
    // GET SINGLE DOUBT
    // ═══════════════════════════════════════════════════════════

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoubtDTO>> getDoubt(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {

        boolean isTeacher = userDetails.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_TEACHER"));

        String role = isTeacher ? "TEACHER" : "STUDENT";
        DoubtDTO doubt = doubtService.getDoubtById(id, role, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.ok(doubt));
    }

    // ═══════════════════════════════════════════════════════════
    // RESOLVE DOUBT
    // ═══════════════════════════════════════════════════════════

    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<DoubtDTO>> resolveDoubt(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(doubtService.resolveDoubt(id)));
    }
}