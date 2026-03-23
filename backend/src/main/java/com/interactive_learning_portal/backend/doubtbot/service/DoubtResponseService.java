/**
 * Service layer for managing responses to doubts/questions.
 *
 * Responsibilities:
 * - Create new responses for doubts submitted by students or teachers.
 * - Attach files to responses using a unified attachment table.
 * - Mark responses as helpful (student feedback on teacher responses).
 * - Retrieve all responses for a given doubt with associated attachments.
 * - Convert `DoubtResponse` entities to `DoubtResponseDTO`s for API responses.
 *
 * Key operations:
 *
 * 1. `createResponse(CreateDoubtResponseRequest req)`:
 *    - Creates a new response for a given doubt.
 *    - Updates the parent doubt status to RESPONDED if the responder is a teacher.
 *    - Saves the response and returns a fully populated `DoubtResponseDTO`.
 *
 * 2. `addAttachmentToResponse(Long responseId, MultipartFile file)`:
 *    - Attaches a file to a specific response.
 *    - Stores the file using `FileStorageService`.
 *    - Saves a `DoubtAttachment` with both `doubtId` and `responseId` set.
 *    - Returns the saved attachment as `AttachmentDTO`.
 *
 * 3. `markHelpful(Long responseId, boolean isHelpful)`:
 *    - Updates the `isHelpful` flag on a response to track student feedback.
 *
 * 4. `getResponsesByDoubt(Long doubtId)`:
 *    - Fetches all responses for a doubt, including attachments.
 *    - Returns a list of `DoubtResponseDTO`s.
 *
 * 5. `toDTO(DoubtResponse r)` (private):
 *    - Converts a `DoubtResponse` entity into a `DoubtResponseDTO`.
 *    - Resolves responder name and image if the responder is a teacher.
 *    - Fetches all attachments associated with the response.
 *
 * Notes:
 * - Uses a unified attachment table; `response_id` distinguishes between question vs response attachments.
 * - Methods are transactional where necessary to maintain data integrity.
 * - Logs creation events for auditing/debugging.
 */
package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.authnotes.dto.TeacherDTO;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.doubtbot.dto.AttachmentDTO;
import com.interactive_learning_portal.backend.doubtbot.dto.CreateDoubtResponseRequest;
import com.interactive_learning_portal.backend.doubtbot.dto.DoubtResponseDTO;
import com.interactive_learning_portal.backend.doubtbot.entity.*;
import com.interactive_learning_portal.backend.doubtbot.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtResponseService {

    private final DoubtRepository doubtRepository;
    private final DoubtResponseRepository responseRepository;
    private final DoubtAttachmentRepository attachmentRepository;   // single repo — no more DoubtResponseAttachmentRepository
    private final TeacherService teacherService;
    private final FileStorageService fileStorageService;

    // ═══════════════════════════════════════════════════════════
    // CREATE RESPONSE
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtResponseDTO createResponse(CreateDoubtResponseRequest req) {

        Doubt doubt = doubtRepository.findById(req.getDoubtId())
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + req.getDoubtId()));

        DoubtResponse response = new DoubtResponse();
        response.setDoubt(doubt);
        response.setResponderId(req.getResponderId());
        response.setResponderRole(req.getResponderRole());
        response.setResponseText(req.getResponseText());
        response.setRelatedVideoId(req.getRelatedVideoId());
        response.setRelatedTopicId(req.getRelatedTopicId());

        if (req.getResponderRole() == DoubtResponse.ResponderRole.TEACHER) {
            doubt.setStatus(Doubt.DoubtStatus.RESPONDED);
            doubtRepository.save(doubt);
        }

        DoubtResponse saved = responseRepository.save(response);
        log.info("Response created: id={} doubt={} role={}", saved.getId(), doubt.getId(), req.getResponderRole());

        return toDTO(saved);
    }

    // ═══════════════════════════════════════════════════════════
    // ATTACH FILE TO RESPONSE — response_id set, same table
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToResponse(Long responseId, MultipartFile file) {

        DoubtResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found: " + responseId));

        String url = fileStorageService.storeFile(file);

        DoubtAttachment attachment = new DoubtAttachment();
        attachment.setDoubt(response.getDoubt());       // doubt_id still required (NOT NULL)
        attachment.setResponse(response);               // response_id set → marks as response attachment
        attachment.setFileUrl(url);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileType(file.getContentType());
        attachment.setFileSizeKb(file.getSize() / 1024);

        DoubtAttachment saved = attachmentRepository.save(attachment);

        return AttachmentDTO.builder()
                .id(saved.getId())
                .doubtId(saved.getDoubt().getId())
                .responseId(saved.getResponse().getId())
                .fileName(saved.getFileName())
                .fileUrl(saved.getFileUrl())
                .fileType(saved.getFileType())
                .fileSizeKb(saved.getFileSizeKb())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    // ═══════════════════════════════════════════════════════════
    // RATE RESPONSE
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtResponseDTO markHelpful(Long responseId, boolean isHelpful) {
        DoubtResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found: " + responseId));

        response.setIsHelpful(isHelpful);
        return toDTO(responseRepository.save(response));
    }

    // ═══════════════════════════════════════════════════════════
    // READ THREAD
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<DoubtResponseDTO> getResponsesByDoubt(Long doubtId) {
        return responseRepository.findByDoubtIdWithAttachments(doubtId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // CONVERTER
    // ═══════════════════════════════════════════════════════════

    private DoubtResponseDTO toDTO(DoubtResponse r) {

        String responderName = "", responderImage = "";
        try {
            if (r.getResponderRole() == DoubtResponse.ResponderRole.TEACHER) {
                TeacherDTO teacher = teacherService.getTeacherById(r.getResponderId());
                responderName = teacher.getFullName();
                responderImage = teacher.getProfileImageUrl();
            }
        } catch (Exception ignored) {}

        // Fetch response attachments from unified table (response_id = r.getId())
        List<AttachmentDTO> attachments = attachmentRepository.findByResponseId(r.getId())
                .stream().map(a -> AttachmentDTO.builder()
                        .id(a.getId())
                        .doubtId(a.getDoubt().getId())
                        .responseId(a.getResponse().getId())
                        .fileName(a.getFileName())
                        .fileUrl(a.getFileUrl())
                        .fileType(a.getFileType())
                        .fileSizeKb(a.getFileSizeKb())
                        .createdAt(a.getCreatedAt())
                        .build()).collect(Collectors.toList());

        return DoubtResponseDTO.builder()
                .id(r.getId())
                .doubtId(r.getDoubt().getId())
                .responderId(r.getResponderId())
                .responderRole(r.getResponderRole())
                .responderName(responderName)
                .responderImageUrl(responderImage)
                .responseText(r.getResponseText())
                .relatedVideoId(r.getRelatedVideoId())
                .relatedTopicId(r.getRelatedTopicId())
                .isHelpful(r.getIsHelpful())
                .isRead(r.getIsRead())
                .attachments(attachments)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}