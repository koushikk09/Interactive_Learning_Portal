package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.doubtbot.dto.CreateResponseRequest;
import com.interactive_learning_portal.backend.doubtbot.dto.DoubtResponseDTO;
import com.interactive_learning_portal.backend.doubtbot.dto.TeacherInfoDTO;
import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import com.interactive_learning_portal.backend.doubtbot.integration.AuthModuleClient;
import com.interactive_learning_portal.backend.doubtbot.repository.DoubtRepository;
import com.interactive_learning_portal.backend.doubtbot.repository.DoubtResponseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DoubtResponseService {

    private final DoubtResponseRepository doubtResponseRepository;
    private final DoubtRepository doubtRepository;
    private final AuthModuleClient authModuleClient;

    // ── Create ───────────────────────────────────────────────────────────────

    public DoubtResponseDTO createResponse(CreateResponseRequest request) {
        log.info("Creating response for doubt: {} by teacher: {}",
                request.getDoubtId(), request.getTeacherId());

        Doubt doubt = doubtRepository.findById(request.getDoubtId())
                .orElseThrow(() -> new RuntimeException("Doubt not found with id: " + request.getDoubtId()));

        // Validate teacher exists in auth-module
        TeacherInfoDTO teacher = authModuleClient.getTeacherById(request.getTeacherId());
        if (teacher == null) {
            throw new RuntimeException("Teacher not found with id: " + request.getTeacherId());
        }

        DoubtResponse response = new DoubtResponse();
        response.setDoubt(doubt);
        response.setTeacherId(request.getTeacherId());
        response.setResponseText(request.getResponseText());
        response.setRelatedVideoId(request.getRelatedVideoId());
        response.setRelatedTopicId(request.getRelatedTopicId());
        response.setIsRead(false);

        response = doubtResponseRepository.save(response);

        // Advance doubt status
        if (doubt.getStatus() == Doubt.DoubtStatus.OPEN) {
            doubt.setStatus(Doubt.DoubtStatus.RESPONDED);
            doubtRepository.save(doubt);
        }

        log.info("Response created successfully with id: {}", response.getId());
        return convertToDTO(response, teacher);
    }

    // ── Read ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DoubtResponseDTO> getResponsesByDoubtId(Long doubtId) {
        log.debug("Fetching responses for doubt: {}", doubtId);
        List<DoubtResponse> responses = doubtResponseRepository.findByDoubtIdWithTeacherDetails(doubtId);
        return responses.stream()
                .map(r -> {
                    TeacherInfoDTO teacher = authModuleClient.getTeacherById(r.getTeacherId());
                    return convertToDTO(r, teacher);
                })
                .collect(Collectors.toList());
    }

    // ── Update ───────────────────────────────────────────────────────────────

    public DoubtResponseDTO markAsHelpful(Long responseId, Boolean isHelpful) {
        log.info("Marking response {} as helpful: {}", responseId, isHelpful);
        DoubtResponse response = doubtResponseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found with id: " + responseId));

        response.setIsHelpful(isHelpful);
        response = doubtResponseRepository.save(response);

        TeacherInfoDTO teacher = authModuleClient.getTeacherById(response.getTeacherId());
        return convertToDTO(response, teacher);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private DoubtResponseDTO convertToDTO(DoubtResponse response, TeacherInfoDTO teacher) {
        return DoubtResponseDTO.builder()
                .id(response.getId())
                .doubtId(response.getDoubt().getId())
                .teacherId(response.getTeacherId())
                .teacherName(teacher != null ? teacher.getFullName() : "Unknown Teacher")
                .teacherProfileImage(teacher != null ? teacher.getProfileImageUrl() : null)
                .responseText(response.getResponseText())
                .relatedVideoId(response.getRelatedVideoId())
                .relatedTopicId(response.getRelatedTopicId())
                .isHelpful(response.getIsHelpful())
                .isRead(response.getIsRead())
                .createdAt(response.getCreatedAt())
                .updatedAt(response.getUpdatedAt())
                .build();
    }
}