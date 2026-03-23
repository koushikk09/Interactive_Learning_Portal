/**Emireddy Roshini - Doubt Clarification module (last updated : 15-03-2026)
 * DoubtResponseController manages all REST APIs related to responses for doubts.
 *
 * This controller allows both STUDENTS and TEACHERS to interact with doubts
 * by posting responses, viewing responses, attaching files, and marking
 * responses as helpful.
 *
 * CORE FEATURES:
 *
 * 1. CREATE RESPONSE:
 *    - Allows authenticated users (student or teacher) to post a response to a doubt.
 *    - Automatically determines the responder's identity and role (TEACHER/STUDENT)
 *      using the JWT authentication details.
 *    - Supports optional linking to related video or topic.
 *
 * 2. FETCH RESPONSES:
 *    - Retrieve all responses associated with a specific doubt.
 *    - Useful for displaying discussion threads under a doubt.
 *
 * 3. ADD ATTACHMENTS:
 *    - Upload files (images, documents, etc.) to a specific response.
 *    - Enhances responses with supporting material.
 *
 * 4. MARK RESPONSE AS HELPFUL:
 *    - Allows marking/unmarking a response as helpful.
 *    - Helps highlight useful answers for better user experience.
 *
 * SECURITY & ROLE HANDLING:
 *    - Uses Spring Security (@AuthenticationPrincipal) to identify the logged-in user.
 *    - Dynamically determines whether the user is a STUDENT or TEACHER.
 *    - Maps authenticated user to respective Student or Teacher entity.
 *
 * DESIGN NOTES:
 *    - Business logic is delegated to DoubtResponseService.
 *    - StudentService and TeacherService are used to resolve domain-specific IDs.
 *    - All responses are wrapped in a standard ApiResponse format for consistency.
 *
 * ENDPOINT BASE PATH:
 *    /api/doubts/responses
 */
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