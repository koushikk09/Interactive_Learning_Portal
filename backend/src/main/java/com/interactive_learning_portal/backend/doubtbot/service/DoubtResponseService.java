package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.authnotes.dto.StudentDTO;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.doubtbot.dto.AttachmentDTO;
import com.interactive_learning_portal.backend.doubtbot.dto.CreateDoubtResponseRequest;
import com.interactive_learning_portal.backend.doubtbot.dto.DoubtResponseDTO;
import com.interactive_learning_portal.backend.doubtbot.entity.*;
import com.interactive_learning_portal.backend.doubtbot.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtResponseService {

    private final DoubtRepository           doubtRepository;
    private final DoubtResponseRepository   responseRepository;
    private final DoubtAttachmentRepository attachmentRepository;
    private final StudentService            studentService;
    private final TeacherService            teacherService;

    // ═══════════════════════════════════════════════════════════
    // CREATE RESPONSE
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtResponseDTO createResponse(CreateDoubtResponseRequest req) {
        Doubt doubt = doubtRepository.findById(req.getDoubtId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Doubt not found: " + req.getDoubtId()));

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
        log.info("Response created id={} doubt={} role={}", saved.getId(),
                doubt.getId(), req.getResponderRole());
        return toDTO(saved);
    }

    // ═══════════════════════════════════════════════════════════
    // ATTACH FILE TO RESPONSE (blob)
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToResponse(Long responseId, MultipartFile file) {
        DoubtResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Response not found: " + responseId));
        try {
            DoubtAttachment att = new DoubtAttachment();
            att.setDoubt(response.getDoubt());
            att.setResponse(response);
            att.setFileName(file.getOriginalFilename());
            att.setMimeType(file.getContentType() != null
                    ? file.getContentType() : "application/octet-stream");
            att.setImageData(file.getBytes());
            att.setFileSizeKb(file.getSize() / 1024);

            DoubtAttachment saved = attachmentRepository.save(att);
            return toAttachmentDTO(saved);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file: " + e.getMessage(), e);
        }
    }

    // ═══════════════════════════════════════════════════════════
    // MARK HELPFUL
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtResponseDTO markHelpful(Long responseId, boolean isHelpful) {
        DoubtResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Response not found: " + responseId));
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
    // CONVERTERS
    // ═══════════════════════════════════════════════════════════

    private DoubtResponseDTO toDTO(DoubtResponse r) {
        String name = "", image = "";
        try {
            if (r.getResponderRole() == DoubtResponse.ResponderRole.STUDENT) {
                StudentDTO s = studentService.getStudentById(r.getResponderId());
                name  = s.getFullName();
                image = s.getProfileImageUrl();
            } else {
                var t = teacherService.getTeacherById(r.getResponderId());
                name  = t.getFullName();
                image = t.getProfileImageUrl();
            }
        } catch (Exception ignored) {}

        List<AttachmentDTO> attDTOs = attachmentRepository.findByResponseId(r.getId())
                .stream().map(this::toAttachmentDTO).collect(Collectors.toList());

        return DoubtResponseDTO.builder()
                .id(r.getId())
                .doubtId(r.getDoubt().getId())
                .responderId(r.getResponderId())
                .responderRole(r.getResponderRole())
                .responderName(name)
                .responderImageUrl(image)
                .responseText(r.getResponseText())
                .relatedVideoId(r.getRelatedVideoId())
                .relatedTopicId(r.getRelatedTopicId())
                .isHelpful(r.getIsHelpful())
                .isRead(r.getIsRead())
                .attachments(attDTOs)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private AttachmentDTO toAttachmentDTO(DoubtAttachment a) {
        String base64 = (a.getImageData() != null)
                ? Base64.getEncoder().encodeToString(a.getImageData())
                : "";

        return AttachmentDTO.builder()
                .id(a.getId())
                .doubtId(a.getDoubt() != null ? a.getDoubt().getId() : null)
                .responseId(a.getResponse() != null ? a.getResponse().getId() : null)
                .fileName(a.getFileName())
                .mimeType(a.getMimeType())
                .imageData(base64)
                .fileSizeKb(a.getFileSizeKb())
                .createdAt(a.getCreatedAt())
                .build();
    }
}