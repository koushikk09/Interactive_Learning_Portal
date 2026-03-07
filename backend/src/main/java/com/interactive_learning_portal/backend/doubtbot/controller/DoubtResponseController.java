package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.doubtbot.dto.ApiResponse;
import com.interactive_learning_portal.backend.doubtbot.dto.CreateResponseRequest;
import com.interactive_learning_portal.backend.doubtbot.dto.DoubtResponseDTO;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtResponseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doubts/responses")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class DoubtResponseController {

    private final DoubtResponseService doubtResponseService;

    // ── Create ────────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> createResponse(
            @Valid @RequestBody CreateResponseRequest request) {

        log.info("POST /api/doubts/responses - Creating response for doubt: {}", request.getDoubtId());
        try {
            DoubtResponseDTO response = doubtResponseService.createResponse(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Response created successfully", response));
        } catch (Exception e) {
            log.error("Error creating response", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create response: " + e.getMessage()));
        }
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @GetMapping("/doubt/{doubtId}")
    public ResponseEntity<ApiResponse<List<DoubtResponseDTO>>> getResponsesByDoubtId(
            @PathVariable Long doubtId) {

        log.info("GET /api/doubts/responses/doubt/{}", doubtId);
        try {
            List<DoubtResponseDTO> responses = doubtResponseService.getResponsesByDoubtId(doubtId);
            return ResponseEntity.ok(ApiResponse.success("Responses fetched successfully", responses));
        } catch (Exception e) {
            log.error("Error fetching responses", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to fetch responses: " + e.getMessage()));
        }
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @PutMapping("/{responseId}/helpful")
    public ResponseEntity<ApiResponse<DoubtResponseDTO>> markAsHelpful(
            @PathVariable Long responseId,
            @RequestParam Boolean isHelpful) {

        log.info("PUT /api/doubts/responses/{}/helpful={}", responseId, isHelpful);
        try {
            DoubtResponseDTO response = doubtResponseService.markAsHelpful(responseId, isHelpful);
            return ResponseEntity.ok(ApiResponse.success("Response updated successfully", response));
        } catch (Exception e) {
            log.error("Error marking response as helpful", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to update response: " + e.getMessage()));
        }
    }
}