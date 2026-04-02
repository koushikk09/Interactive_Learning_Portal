package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.authnotes.dto.TeacherDTO;
import com.interactive_learning_portal.backend.authnotes.dto.StudentDTO;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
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

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtResponseService {

    private final DoubtRepository doubtRepository;
    private final DoubtResponseRepository responseRepository;
    private final DoubtAttachmentRepository attachmentRepository;
    private final TeacherService teacherService;
    private final StudentService studentService;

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
    // ATTACH FILE TO RESPONSE
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToResponse(Long responseId, MultipartFile file) {

        DoubtResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found: " + responseId));

        try {
            byte[] fileBytes = file.getBytes();
            String base64Data = Base64.getEncoder().encodeToString(fileBytes);

            DoubtAttachment attachment = new DoubtAttachment();
            attachment.setDoubt(response.getDoubt());       // doubt_id still required (NOT NULL)
            attachment.setResponse(response);               // response_id set → marks as response attachment
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileData(fileBytes);              // Store as BLOB
            attachment.setFileType(file.getContentType());
            attachment.setFileSizeKb(file.getSize() / 1024);
            attachment.setBase64Data(base64Data);           // Store base64 for frontend
            attachment.setUploadedByStudent(false);         // Uploaded by teacher

            DoubtAttachment saved = attachmentRepository.save(attachment);

            return AttachmentDTO.builder()
                    .id(saved.getId())
                    .doubtId(saved.getDoubt().getId())
                    .responseId(saved.getResponse().getId())
                    .fileName(saved.getFileName())
                    .fileType(saved.getFileType())
                    .fileSizeKb(saved.getFileSizeKb())
                    .base64Data(saved.getBase64Data())      // Use base64Data instead of fileUrl
                    .createdAt(saved.getCreatedAt())
                    .build();
        } catch (Exception e) {
            log.error("Failed to store attachment", e);
            throw new RuntimeException("Could not store file: " + e.getMessage());
        }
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
            } else {
                StudentDTO student = studentService.getStudentById(r.getResponderId());
                responderName = student.getFullName();
                responderImage = student.getProfileImageUrl();
            }
        } catch (Exception ignored) {}

        // Fetch response attachments from unified table (response_id = r.getId())
        List<AttachmentDTO> attachments = attachmentRepository.findByResponseId(r.getId())
                .stream().map(a -> AttachmentDTO.builder()
                        .id(a.getId())
                        .doubtId(a.getDoubt().getId())
                        .responseId(a.getResponse().getId())
                        .fileName(a.getFileName())
                        .fileType(a.getFileType())
                        .fileSizeKb(a.getFileSizeKb())
                        .base64Data(a.getBase64Data())  // Use base64Data instead of fileUrl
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