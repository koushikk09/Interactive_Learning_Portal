package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/doubts/responses")
@RequiredArgsConstructor
public class DoubtResponseController {

    private final DoubtResponseService responseService;

    // POST /api/doubts/responses
    // Body: { doubtId, responderId, responderRole (TEACHER/STUDENT), responseText, relatedVideoId?, relatedTopicId? }
    @PostMapping
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> createResponse(
            @RequestBody CreateDoubtResponseRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(responseService.createResponse(req)));
    }

    // GET /api/doubts/responses/doubt/{doubtId}
    // Full conversation thread for a doubt
    @GetMapping("/doubt/{doubtId}")
    public ResponseEntity<ApiResponse<List<DoubtResponseDTO>>> getResponsesForDoubt(
            @PathVariable Long doubtId) {
        return ResponseEntity.ok(ApiResponse.ok(responseService.getResponsesByDoubt(doubtId)));
    }

    // POST /api/doubts/responses/{responseId}/attachments
    // Teacher attaches a file to their response
    @PostMapping("/{responseId}/attachments")
    public ResponseEntity<ApiResponse<DoubtResponseAttachmentDTO>> addAttachmentToResponse(
            @PathVariable Long responseId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok(responseService.addAttachmentToResponse(responseId, file)));
    }

    // PUT /api/doubts/responses/{responseId}/helpful?isHelpful=true
    // Student rates a teacher's response
    @PutMapping("/{responseId}/helpful")
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> markHelpful(
            @PathVariable Long responseId,
            @RequestParam boolean isHelpful) {
        return ResponseEntity.ok(ApiResponse.ok(responseService.markHelpful(responseId, isHelpful)));
    }
}