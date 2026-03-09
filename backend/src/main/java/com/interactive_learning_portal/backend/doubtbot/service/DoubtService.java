package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.authnotes.dto.StudentDTO;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.entity.*;
import com.interactive_learning_portal.backend.doubtbot.repository.*;
import com.interactive_learning_portal.backend.payment.repository.StudentPurchaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtService {

    private final DoubtRepository doubtRepository;
    private final DoubtAttachmentRepository attachmentRepository;
    private final DoubtResponseRepository responseRepository;
    private final StudentPurchaseRepository purchaseRepository;
    private final SubjectRepository subjectRepository;
    private final StudentService studentService;
    private final FileStorageService fileStorageService;

    // ═══════════════════════════════════════════════════════════
    // CREATE
    // ═══════════════════════════════════════════════════════════

    /**
     * Creates a doubt. Validates the student has purchased the subject first.
     */
    @Transactional
    public DoubtDTO createDoubt(CreateDoubtRequest req) {

        // 1. Purchase access check
        boolean hasAccess = purchaseRepository.hasActiveAccessToSubject(req.getStudentId(), req.getSubjectId());
        if (!hasAccess) {
            throw new RuntimeException("You do not have an active subscription for this subject.");
        }

        // 2. Persist doubt
        Doubt doubt = new Doubt();
        doubt.setStudentId(req.getStudentId());
        doubt.setSubjectId(req.getSubjectId());
        doubt.setChapterId(req.getChapterId());
        doubt.setTopicId(req.getTopicId());
        doubt.setTitle(req.getTitle());
        doubt.setQuestionText(req.getQuestionText());

        Doubt saved = doubtRepository.save(doubt);
        log.info("Doubt created: id={} student={}", saved.getId(), saved.getStudentId());

        return toDTO(saved, false);
    }

    /**
     * Upload a file attachment to the doubt question.
     */
    @Transactional
    public DoubtAttachmentDTO addAttachmentToDoubt(Long doubtId, MultipartFile file) {

        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        String url = fileStorageService.storeFile(file);

        DoubtAttachment attachment = new DoubtAttachment();
        attachment.setDoubt(doubt);
        attachment.setFileUrl(url);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileType(file.getContentType());
        attachment.setFileSizeKb(file.getSize() / 1024);

        DoubtAttachment saved = attachmentRepository.save(attachment);
        return toAttachmentDTO(saved);
    }

    // ═══════════════════════════════════════════════════════════
    // READ — STUDENT
    // ═══════════════════════════════════════════════════════════

    /**
     * Returns all doubts for a student (list view — no responses).
     */
    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudent(Long studentId) {
        return doubtRepository.findByStudentIdOrderByCreatedAtDesc(studentId)
                .stream()
                .map(d -> toDTO(d, false))
                .collect(Collectors.toList());
    }

    /**
     * Returns doubts for student filtered by exact subjectId.
     */
    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudentAndSubject(Long studentId, Long subjectId) {
        return doubtRepository.findByStudentIdAndSubjectIdOrderByCreatedAtDesc(studentId, subjectId)
                .stream()
                .map(d -> toDTO(d, false))
                .collect(Collectors.toList());
    }

    /**
     * Student sidebar: subject name groups JEE Maths + EAMCET Maths together.
     */
    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudentAndSubjectName(Long studentId, String subjectName) {
        List<Long> subjectIds = subjectRepository.findByName(subjectName)
                .stream()
                .map(Subject::getId)
                .collect(Collectors.toList());

        if (subjectIds.isEmpty()) return List.of();

        return doubtRepository.findByStudentIdAndSubjectIdIn(studentId, subjectIds)
                .stream()
                .map(d -> toDTO(d, false))
                .collect(Collectors.toList());
    }

    /**
     * Returns purchased subjects with unread teacher response counts.
     * Used for student sidebar notification badges.
     */
    @Transactional(readOnly = true)
    public List<SubjectWithUnreadDTO> getStudentAccessibleSubjectsWithUnread(Long studentId) {
        List<Long> subjectIds = purchaseRepository.findAccessibleSubjectIdsByStudentId(studentId);

        return subjectIds.stream().map(subjectId -> {
            Subject subject = subjectRepository.findById(subjectId).orElse(null);
            if (subject == null) return null;

            List<Long> ids = List.of(subjectId);
            Long unread = doubtRepository.countUnreadTeacherResponsesByStudentAndSubjects(studentId, ids);

            return SubjectWithUnreadDTO.builder()
                    .subjectId(subjectId)
                    .subjectName(subject.getName())
                    .unreadCount(unread != null ? unread : 0L)
                    .build();
        }).filter(s -> s != null).collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // READ — TEACHER
    // ═══════════════════════════════════════════════════════════

    /**
     * Teacher sidebar: distinct subject names from all student doubts.
     */
    @Transactional(readOnly = true)
    public List<String> getDistinctSubjectNamesForTeacher() {
        return subjectRepository.findAll()
                .stream()
                .map(Subject::getName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Teacher clicks subject name → all doubts across all matching subjects.
     * status = null means ALL doubts.
     */
    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsBySubjectName(String subjectName, Doubt.DoubtStatus status) {
        List<Long> subjectIds = subjectRepository.findByName(subjectName)
                .stream()
                .map(Subject::getId)
                .collect(Collectors.toList());

        if (subjectIds.isEmpty()) return List.of();

        List<Doubt> doubts = (status == null)
                ? doubtRepository.findBySubjectIdInOrderByCreatedAtDesc(subjectIds)
                : doubtRepository.findBySubjectIdInAndStatusOrderByCreatedAtDesc(subjectIds, status);

        return doubts.stream().map(d -> toDTO(d, false)).collect(Collectors.toList());
    }

    /**
     * Teacher: doubts by exact subjectId.
     */
    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsBySubjectId(Long subjectId, Doubt.DoubtStatus status) {
        List<Doubt> doubts = (status == null)
                ? doubtRepository.findBySubjectIdOrderByCreatedAtDesc(subjectId)
                : doubtRepository.findBySubjectIdAndStatusOrderByCreatedAtDesc(subjectId, status);

        return doubts.stream().map(d -> toDTO(d, false)).collect(Collectors.toList());
    }

    /**
     * Teacher: list of students who posted doubts in a subject.
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsBySubjectName(String subjectName) {
        List<Long> subjectIds = subjectRepository.findByName(subjectName)
                .stream().map(Subject::getId).collect(Collectors.toList());

        List<Long> studentIds = doubtRepository.findDistinctStudentIdsBySubjectIds(subjectIds);

        return studentIds.stream()
                .map(id -> {
                    try { return studentService.getStudentById(id); }
                    catch (Exception e) { return null; }
                })
                .filter(s -> s != null)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // READ — SINGLE DOUBT (marks responses as read)
    // ═══════════════════════════════════════════════════════════

    /**
     * Full doubt detail with all responses and attachments.
     * Also marks teacher responses as read (student opened the thread).
     */
    @Transactional
    public DoubtDTO getDoubtById(Long doubtId) {
        Doubt doubt = doubtRepository.findByIdWithAttachments(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        // Mark teacher responses read now that student opened the doubt
        int marked = responseRepository.markTeacherResponsesAsRead(doubtId);
        if (marked > 0) log.debug("Marked {} teacher responses as read for doubt {}", marked, doubtId);

        return toDTO(doubt, true);
    }

    // ═══════════════════════════════════════════════════════════
    // RESOLVE
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO resolveDoubt(Long doubtId) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        doubt.setResolved(true);
        doubt.setResolvedAt(LocalDateTime.now());
        doubt.setStatus(Doubt.DoubtStatus.RESOLVED);

        return toDTO(doubtRepository.save(doubt), false);
    }

    // ═══════════════════════════════════════════════════════════
    // SCHEDULER — auto-delete resolved doubts after 7 days
    // ═══════════════════════════════════════════════════════════

    @Scheduled(cron = "0 0 2 * * *")   // runs at 2 AM every day
    @Transactional
    public void deleteOldResolvedDoubts() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        List<Doubt> old = doubtRepository.findResolvedBefore(cutoff);
        if (!old.isEmpty()) {
            doubtRepository.deleteAll(old);
            log.info("Auto-deleted {} resolved doubts older than 7 days", old.size());
        }
    }

    // ═══════════════════════════════════════════════════════════
    // CONVERSION HELPERS
    // ═══════════════════════════════════════════════════════════

    private DoubtDTO toDTO(Doubt d, boolean includeResponses) {

        // Resolve student name
        String studentName = "";
        String studentImage = "";
        try {
            StudentDTO student = studentService.getStudentById(d.getStudentId());
            studentName = student.getFullName();
            studentImage = student.getProfileImageUrl();
        } catch (Exception ignored) {}

        // Resolve subject name
        String subjectName = subjectRepository.findById(d.getSubjectId())
                .map(Subject::getName).orElse("");

        List<DoubtAttachmentDTO> attachmentDTOs = d.getAttachments() == null ? List.of() :
                d.getAttachments().stream().map(this::toAttachmentDTO).collect(Collectors.toList());

        List<DoubtResponseDTO> responseDTOs = null;
        if (includeResponses) {
            List<DoubtResponse> responses = responseRepository.findByDoubtIdWithAttachments(d.getId());
            responseDTOs = responses.stream().map(this::toResponseDTO).collect(Collectors.toList());
        }

        return DoubtDTO.builder()
                .id(d.getId())
                .studentId(d.getStudentId())
                .studentName(studentName)
                .studentImageUrl(studentImage)
                .subjectId(d.getSubjectId())
                .subjectName(subjectName)
                .chapterId(d.getChapterId())
                .topicId(d.getTopicId())
                .title(d.getTitle())
                .questionText(d.getQuestionText())
                .status(d.getStatus())
                .resolved(d.getResolved())
                .resolvedAt(d.getResolvedAt())
                .attachments(attachmentDTOs)
                .responses(responseDTOs)
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }

    private DoubtResponseDTO toResponseDTO(DoubtResponse r) {

        String responderName = "";
        String responderImage = "";

        try {
            if (r.getResponderRole() == DoubtResponse.ResponderRole.TEACHER) {
                // We only have TeacherDTO — get name from there.
                // TeacherService is NOT injected here to keep things simple.
                // The controller can enrich if needed, or inject TeacherService below.
                responderName = "Teacher";
            } else {
                StudentDTO s = studentService.getStudentById(r.getResponderId());
                responderName = s.getFullName();
                responderImage = s.getProfileImageUrl();
            }
        } catch (Exception ignored) {}

        List<DoubtResponseAttachmentDTO> attachmentDTOs = r.getAttachments() == null ? List.of() :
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
                .attachments(attachmentDTOs)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private DoubtAttachmentDTO toAttachmentDTO(DoubtAttachment a) {
        return DoubtAttachmentDTO.builder()
                .id(a.getId())
                .fileUrl(a.getFileUrl())
                .fileName(a.getFileName())
                .fileType(a.getFileType())
                .fileSizeKb(a.getFileSizeKb())
                .createdAt(a.getCreatedAt())
                .build();
    }
}