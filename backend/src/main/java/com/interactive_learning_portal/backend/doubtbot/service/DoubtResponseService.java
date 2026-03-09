package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.authnotes.dto.TeacherDTO;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.doubtbot.dto.CreateDoubtResponseRequest;
import com.interactive_learning_portal.backend.doubtbot.dto.DoubtResponseAttachmentDTO;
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
    private final DoubtResponseAttachmentRepository responseAttachmentRepository;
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

        // Update doubt status
        if (req.getResponderRole() == DoubtResponse.ResponderRole.TEACHER) {
            doubt.setStatus(Doubt.DoubtStatus.RESPONDED);
            doubtRepository.save(doubt);
        }

        DoubtResponse saved = responseRepository.save(response);
        log.info("Response created: id={} doubt={} role={}", saved.getId(), doubt.getId(), req.getResponderRole());

        return toDTO(saved);
    }

    // ═══════════════════════════════════════════════════════════
    // ATTACH FILE TO RESPONSE
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtResponseAttachmentDTO addAttachmentToResponse(Long responseId, MultipartFile file) {

        DoubtResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found: " + responseId));

        String url = fileStorageService.storeFile(file);

        DoubtResponseAttachment attachment = new DoubtResponseAttachment();
        attachment.setResponse(response);
        attachment.setFileUrl(url);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileType(file.getContentType());
        attachment.setFileSizeKb(file.getSize() / 1024);

        DoubtResponseAttachment saved = responseAttachmentRepository.save(attachment);

        return DoubtResponseAttachmentDTO.builder()
                .id(saved.getId())
                .fileUrl(saved.getFileUrl())
                .fileName(saved.getFileName())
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
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // CONVERTER
    // ═══════════════════════════════════════════════════════════

    private DoubtResponseDTO toDTO(DoubtResponse r) {

        String responderName = "";
        String responderImage = "";

        try {
            if (r.getResponderRole() == DoubtResponse.ResponderRole.TEACHER) {
                TeacherDTO teacher = teacherService.getTeacherById(r.getResponderId());
                responderName = teacher.getFullName();
                responderImage = teacher.getProfileImageUrl();
            }
            // STUDENT responder name resolved by DoubtService (which has StudentService)
        } catch (Exception ignored) {}

        List<DoubtResponseAttachmentDTO> attachments = r.getAttachments() == null ? List.of() :
                r.getAttachments().stream().map(a -> DoubtResponseAttachmentDTO.builder()
                        .id(a.getId())
                        .fileUrl(a.getFileUrl())
                        .fileName(a.getFileName())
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