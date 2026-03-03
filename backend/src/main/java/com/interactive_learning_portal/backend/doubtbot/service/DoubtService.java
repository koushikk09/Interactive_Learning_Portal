package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment;
import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import com.interactive_learning_portal.backend.doubtbot.integration.AuthModuleClient;
import com.interactive_learning_portal.backend.doubtbot.integration.CourseModuleClient;
import com.interactive_learning_portal.backend.doubtbot.repository.DoubtAttachmentRepository;
import com.interactive_learning_portal.backend.doubtbot.repository.DoubtRepository;
import com.interactive_learning_portal.backend.doubtbot.repository.DoubtResponseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DoubtService {

    private final DoubtRepository doubtRepository;
    private final DoubtResponseRepository doubtResponseRepository;
    private final DoubtAttachmentRepository doubtAttachmentRepository;
    private final AuthModuleClient authModuleClient;
    private final CourseModuleClient courseModuleClient;

    // ── Create ────────────────────────────────────────────────────────────────

    public DoubtDTO createDoubt(CreateDoubtRequest request) {
        log.info("Creating doubt for student: {}, subject: {}",
                request.getStudentId(), request.getSubjectId());

        // Validate student exists in auth-module
        StudentInfoDTO student = authModuleClient.getStudentById(request.getStudentId());
        if (student == null) {
            throw new RuntimeException("Student not found with id: " + request.getStudentId());
        }

        // Validate subject exists in course-module (optional soft validation)
        SubjectInfoDTO subject = courseModuleClient.getSubjectById(request.getSubjectId());
        if (subject == null) {
            throw new RuntimeException("Subject not found with id: " + request.getSubjectId());
        }

        Doubt doubt = new Doubt();
        doubt.setStudentId(request.getStudentId());
        doubt.setCourseId(request.getCourseId());
        doubt.setSubjectId(request.getSubjectId());
        doubt.setChapterId(request.getChapterId());
        doubt.setTopicId(request.getTopicId());
        doubt.setTitle(request.getTitle());
        doubt.setQuestionText(request.getQuestionText());
        doubt.setStatus(Doubt.DoubtStatus.OPEN);
        doubt.setIsActive(true);
        doubt.setResolved(false);

        doubt = doubtRepository.save(doubt);
        log.info("Doubt created successfully with id: {}", doubt.getId());

        return buildDoubtDTO(doubt, student, subject);
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DoubtDTO> getStudentDoubts(Long studentId) {
        log.debug("Fetching doubts for student: {}", studentId);
        StudentInfoDTO student = authModuleClient.getStudentById(studentId);
        List<Doubt> doubts = doubtRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        return doubts.stream()
                .map(d -> buildDoubtDTO(d, student, courseModuleClient.getSubjectById(d.getSubjectId())))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsBySubject(Long subjectId, String status) {
        log.debug("Fetching doubts for subject: {}, status: {}", subjectId, status);

        SubjectInfoDTO subject = courseModuleClient.getSubjectById(subjectId);

        List<Doubt> doubts;
        if (status != null && !status.equalsIgnoreCase("ALL")) {
            Doubt.DoubtStatus doubtStatus = Doubt.DoubtStatus.valueOf(status.toUpperCase());
            doubts = doubtRepository.findBySubjectIdAndStatusOrderByCreatedAtDesc(subjectId, doubtStatus);
        } else {
            doubts = doubtRepository.findBySubjectIdOrderByCreatedAtDesc(subjectId);
        }

        return doubts.stream()
                .map(d -> buildDoubtDTO(d, authModuleClient.getStudentById(d.getStudentId()), subject))
                .collect(Collectors.toList());
    }

    @Transactional
    public DoubtDTO getDoubtById(Long doubtId) {
        log.debug("Fetching doubt details for id: {}", doubtId);

        Doubt doubt = doubtRepository.findByIdWithDetails(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found with id: " + doubtId));

        // Mark all responses as read when student views the doubt
        doubtResponseRepository.markAllAsReadByDoubtId(doubtId);

        StudentInfoDTO student = authModuleClient.getStudentById(doubt.getStudentId());
        SubjectInfoDTO subject = courseModuleClient.getSubjectById(doubt.getSubjectId());

        return buildDoubtDTO(doubt, student, subject);
    }

    @Transactional(readOnly = true)
    public List<StudentDoubtListDTO> getStudentsBySubject(Long subjectId) {
        log.debug("Fetching students for subject: {}", subjectId);

        List<Long> studentIds = doubtRepository.findDistinctStudentIdsBySubjectId(subjectId);

        return studentIds.stream()
                .map(studentId -> {
                    StudentInfoDTO student = authModuleClient.getStudentById(studentId);
                    if (student == null) return null;

                    List<Doubt> studentDoubts = doubtRepository
                            .findByStudentIdAndSubjectIdOrderByCreatedAtDesc(studentId, subjectId);

                    long openDoubts = studentDoubts.stream()
                            .filter(d -> d.getStatus() == Doubt.DoubtStatus.OPEN)
                            .count();

                    LocalDateTime lastDoubtTime = studentDoubts.isEmpty()
                            ? null
                            : studentDoubts.get(0).getCreatedAt();

                    return StudentDoubtListDTO.builder()
                            .studentId(student.getId())
                            .studentName(student.getFullName())
                            .studentEmail(student.getEmail())
                            .profileImageUrl(student.getProfileImageUrl())
                            .lastDoubtTimestamp(lastDoubtTime)
                            .totalDoubts((long) studentDoubts.size())
                            .openDoubts(openDoubts)
                            .build();
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getStudentDoubtsBySubject(Long studentId, Long subjectId) {
        log.debug("Fetching doubts for student: {} in subject: {}", studentId, subjectId);

        StudentInfoDTO student = authModuleClient.getStudentById(studentId);
        SubjectInfoDTO subject = courseModuleClient.getSubjectById(subjectId);

        List<Doubt> doubts = doubtRepository
                .findByStudentIdAndSubjectIdOrderByCreatedAtDesc(studentId, subjectId);

        return doubts.stream()
                .map(d -> buildDoubtDTO(d, student, subject))
                .collect(Collectors.toList());
    }

    // ── Update ────────────────────────────────────────────────────────────────

    public DoubtDTO markDoubtAsResolved(Long doubtId) {
        log.info("Marking doubt as resolved: {}", doubtId);

        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found with id: " + doubtId));

        doubt.setResolved(true);
        doubt.setStatus(Doubt.DoubtStatus.RESOLVED);
        doubt.setResolvedAt(LocalDateTime.now());

        doubt = doubtRepository.save(doubt);

        StudentInfoDTO student = authModuleClient.getStudentById(doubt.getStudentId());
        SubjectInfoDTO subject = courseModuleClient.getSubjectById(doubt.getSubjectId());

        return buildDoubtDTO(doubt, student, subject);
    }

    // ── Unread count ──────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Long getUnreadCount(Long studentId, Long subjectId) {
        if (subjectId != null) {
            return doubtRepository.countUnreadResponsesByStudentIdAndSubjectId(studentId, subjectId);
        }
        return doubtRepository.countUnreadResponsesByStudentId(studentId);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Assembles a {@link DoubtDTO} from the entity and pre-fetched cross-module info.
     */
    private DoubtDTO buildDoubtDTO(Doubt doubt, StudentInfoDTO student, SubjectInfoDTO subject) {

        List<DoubtAttachmentDTO> attachmentDTOs = doubt.getAttachments().stream()
                .map(this::convertAttachmentToDTO)
                .collect(Collectors.toList());

        List<DoubtResponse> rawResponses = doubtResponseRepository
                .findByDoubtIdWithTeacherDetails(doubt.getId());

        List<DoubtResponseDTO> responseDTOs = rawResponses.stream()
                .map(r -> {
                    TeacherInfoDTO teacher = authModuleClient.getTeacherById(r.getTeacherId());
                    return convertResponseToDTO(r, teacher);
                })
                .collect(Collectors.toList());

        long unreadCount = doubtResponseRepository.countByDoubtIdAndIsReadFalse(doubt.getId());

        return DoubtDTO.builder()
                .id(doubt.getId())
                .studentId(doubt.getStudentId())
                .studentName(student != null ? student.getFullName() : null)
                .studentEmail(student != null ? student.getEmail() : null)
                .studentProfileImageUrl(student != null ? student.getProfileImageUrl() : null)
                .courseId(doubt.getCourseId())
                .subjectId(doubt.getSubjectId())
                .subjectName(subject != null ? subject.getName() : null)
                .courseTitle(subject != null ? subject.getCourseName() : null)
                .chapterId(doubt.getChapterId())
                .topicId(doubt.getTopicId())
                .title(doubt.getTitle())
                .questionText(doubt.getQuestionText())
                .status(doubt.getStatus().name())
                .resolved(doubt.getResolved())
                .resolvedAt(doubt.getResolvedAt())
                .createdAt(doubt.getCreatedAt())
                .updatedAt(doubt.getUpdatedAt())
                .attachments(attachmentDTOs)
                .responses(responseDTOs)
                .unreadResponseCount(unreadCount)
                .totalResponseCount((long) responseDTOs.size())
                .build();
    }

    private DoubtAttachmentDTO convertAttachmentToDTO(DoubtAttachment attachment) {
        return DoubtAttachmentDTO.builder()
                .id(attachment.getId())
                .doubtId(attachment.getDoubt().getId())
                .fileUrl(attachment.getFileUrl())
                .fileType(attachment.getFileType())
                .fileSizeKb(attachment.getFileSizeKb())
                .uploadedByStudent(attachment.getUploadedByStudent())
                .createdAt(attachment.getCreatedAt())
                .build();
    }

    private DoubtResponseDTO convertResponseToDTO(DoubtResponse response, TeacherInfoDTO teacher) {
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