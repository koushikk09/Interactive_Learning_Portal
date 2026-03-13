package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/doubts/responses")
@RequiredArgsConstructor
public class DoubtResponseController {

    private final DoubtResponseService responseService;
    private final StudentService studentService;
    private final TeacherService teacherService;

    // POST /api/doubts/responses
    // Body only needs: doubtId, responseText, relatedVideoId (opt), relatedTopicId (opt)
    // responderId + responderRole are resolved from the JWT token
    @PostMapping
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> createResponse(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody CreateDoubtResponseRequest req) {

        Long userId = userDetails.getId();
        boolean isTeacher = userDetails.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_TEACHER"));

        if (isTeacher) {
            Long teacherId = teacherService.getTeacherByUserId(userId).getId();
            req.setResponderId(teacherId);
            req.setResponderRole(DoubtResponse.ResponderRole.TEACHER);
        } else {
            Long studentId = studentService.getStudentByUserId(userId).getId();
            req.setResponderId(studentId);
            req.setResponderRole(DoubtResponse.ResponderRole.STUDENT);
        }

        return ResponseEntity.ok(ApiResponse.ok(responseService.createResponse(req)));
    }

    // GET /api/doubts/responses/doubt/{doubtId}
    @GetMapping("/doubt/{doubtId}")
    public ResponseEntity<ApiResponse<List<DoubtResponseDTO>>> getResponsesForDoubt(
            @PathVariable Long doubtId) {

        return ResponseEntity.ok(ApiResponse.ok(responseService.getResponsesByDoubt(doubtId)));
    }

    // POST /api/doubts/responses/{responseId}/attachments
    @PostMapping("/{responseId}/attachments")
    public ResponseEntity<ApiResponse<AttachmentDTO>> addAttachmentToResponse(
            @PathVariable Long responseId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(ApiResponse.ok(
                responseService.addAttachmentToResponse(responseId, file)));
    }

    // PUT /api/doubts/responses/{responseId}/helpful?isHelpful=true
    @PutMapping("/{responseId}/helpful")
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> markHelpful(
            @PathVariable Long responseId,
            @RequestParam boolean isHelpful) {

        return ResponseEntity.ok(ApiResponse.ok(responseService.markHelpful(responseId, isHelpful)));
    }
}