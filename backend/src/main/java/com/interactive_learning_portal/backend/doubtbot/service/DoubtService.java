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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtService {

    private final DoubtRepository doubtRepository;
    private final DoubtAttachmentRepository attachmentRepository;   // single merged repo
    private final DoubtResponseRepository responseRepository;
    private final StudentPurchaseRepository purchaseRepository;
    private final SubjectRepository subjectRepository;
    private final StudentService studentService;
    private final FileStorageService fileStorageService;

    // ═══════════════════════════════════════════════════════════
    // PRIVATE HELPERS — purchase access (direct + bundle)
    // ═══════════════════════════════════════════════════════════

    private List<Long> getAccessibleSubjectIds(Long studentId) {
        List<Long> ids = new ArrayList<>();
        ids.addAll(purchaseRepository.findDirectSubjectIdsByStudentId(studentId));
        ids.addAll(purchaseRepository.findBundleSubjectIdsByStudentId(studentId));
        return ids.stream().distinct().collect(Collectors.toList());
    }

    private boolean hasAccessToSubject(Long studentId, Long subjectId) {
        return purchaseRepository.hasDirectAccessToSubject(studentId, subjectId) >0
                || purchaseRepository.hasBundleAccessToSubject(studentId, subjectId)>0;
    }

    // ═══════════════════════════════════════════════════════════
    // CREATE — DOUBT
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO createDoubt(CreateDoubtRequest req) {

        boolean hasAccess = hasAccessToSubject(req.getStudentId(), req.getSubjectId());
        if (!hasAccess) {
            throw new RuntimeException("You do not have an active subscription for this subject.");
        }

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

    // ═══════════════════════════════════════════════════════════
    // CREATE — DOUBT ATTACHMENT (question attachment, response=null)
    // Stored in: doubt_attachments table, response_id IS NULL
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToDoubt(Long doubtId, MultipartFile file) {

        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        String url = fileStorageService.storeFile(file);

        DoubtAttachment attachment = new DoubtAttachment();
        attachment.setDoubt(doubt);
        attachment.setResponse(null);           // null = question attachment
        attachment.setFileUrl(url);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileType(file.getContentType());
        attachment.setFileSizeKb(file.getSize() / 1024);

        return toAttachmentDTO(attachmentRepository.save(attachment));
    }

    // ═══════════════════════════════════════════════════════════
    // READ — STUDENT
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudent(Long studentId) {
        return doubtRepository.findByStudentIdOrderByCreatedAtDesc(studentId)
                .stream().map(d -> toDTO(d, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudentAndSubject(Long studentId, Long subjectId) {
        return doubtRepository.findByStudentIdAndSubjectIdOrderByCreatedAtDesc(studentId, subjectId)
                .stream().map(d -> toDTO(d, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudentAndSubjectName(Long studentId, String subjectName) {
        List<Long> subjectIds = subjectRepository.findByName(subjectName)
                .stream().map(Subject::getId).collect(Collectors.toList());

        if (subjectIds.isEmpty()) return List.of();

        return doubtRepository.findByStudentIdAndSubjectIdIn(studentId, subjectIds)
                .stream().map(d -> toDTO(d, false)).collect(Collectors.toList());
    }

    /**
     * Student sidebar — purchased subjects with unread counts.
     * Handles both direct course purchases AND bundle purchases (subject_id=NULL course).
     * e.g. JEE Full Course expands to Physics, Chemistry, Maths.
     */
    @Transactional(readOnly = true)
    public List<SubjectWithUnreadDTO> getStudentAccessibleSubjectsWithUnread(Long studentId) {

        List<Long> subjectIds = getAccessibleSubjectIds(studentId);

        return subjectIds.stream().map(subjectId -> {
            Subject subject = subjectRepository.findById(subjectId).orElse(null);
            if (subject == null) return null;

            Long unread = doubtRepository.countUnreadTeacherResponsesByStudentAndSubjects(
                    studentId, List.of(subjectId));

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

    @Transactional(readOnly = true)
    public List<String> getDistinctSubjectNamesForTeacher() {
        return subjectRepository.findAll().stream()
                .map(Subject::getName).distinct().sorted().collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsBySubjectName(String subjectName, Doubt.DoubtStatus status) {
        List<Long> subjectIds = subjectRepository.findByName(subjectName)
                .stream().map(Subject::getId).collect(Collectors.toList());

        if (subjectIds.isEmpty()) return List.of();

        List<Doubt> doubts = (status == null)
                ? doubtRepository.findBySubjectIdInOrderByCreatedAtDesc(subjectIds)
                : doubtRepository.findBySubjectIdInAndStatusOrderByCreatedAtDesc(subjectIds, status);

        return doubts.stream().map(d -> toDTO(d, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsBySubjectId(Long subjectId, Doubt.DoubtStatus status) {
        List<Doubt> doubts = (status == null)
                ? doubtRepository.findBySubjectIdOrderByCreatedAtDesc(subjectId)
                : doubtRepository.findBySubjectIdAndStatusOrderByCreatedAtDesc(subjectId, status);

        return doubts.stream().map(d -> toDTO(d, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsBySubjectName(String subjectName) {
        List<Long> subjectIds = subjectRepository.findByName(subjectName)
                .stream().map(Subject::getId).collect(Collectors.toList());

        return doubtRepository.findDistinctStudentIdsBySubjectIds(subjectIds).stream()
                .map(id -> {
                    try { return studentService.getStudentById(id); }
                    catch (Exception e) { return null; }
                })
                .filter(s -> s != null)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // READ — SINGLE DOUBT (marks teacher responses as read)
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO getDoubtById(Long doubtId) {
        Doubt doubt = doubtRepository.findByIdWithAttachments(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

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

    @Scheduled(cron = "0 0 2 * * *")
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
    // CONVERTERS
    // ═══════════════════════════════════════════════════════════

    private DoubtDTO toDTO(Doubt d, boolean includeResponses) {

        String studentName = "", studentImage = "";
        try {
            StudentDTO student = studentService.getStudentById(d.getStudentId());
            studentName  = student.getFullName();
            studentImage = student.getProfileImageUrl();
        } catch (Exception ignored) {}

        String subjectName = subjectRepository.findById(d.getSubjectId())
                .map(Subject::getName).orElse("");

        // Only question attachments — response_id IS NULL
        List<AttachmentDTO> attachmentDTOs = attachmentRepository
                .findByDoubtIdAndResponseIsNull(d.getId())
                .stream().map(this::toAttachmentDTO).collect(Collectors.toList());

        // Responses + their attachments — response_id IS NOT NULL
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

        String responderName = "", responderImage = "";
        try {
            if (r.getResponderRole() == DoubtResponse.ResponderRole.STUDENT) {
                StudentDTO s = studentService.getStudentById(r.getResponderId());
                responderName  = s.getFullName();
                responderImage = s.getProfileImageUrl();
            } else {
                responderName = "Teacher";
            }
        } catch (Exception ignored) {}

        // Response attachments — response_id = r.getId()
        List<AttachmentDTO> attachmentDTOs = attachmentRepository
                .findByResponseId(r.getId())
                .stream().map(this::toAttachmentDTO).collect(Collectors.toList());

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

    // Single converter — works for both question and response attachments
    private AttachmentDTO toAttachmentDTO(DoubtAttachment a) {
        return AttachmentDTO.builder()
                .id(a.getId())
                .doubtId(a.getDoubt() != null ? a.getDoubt().getId() : null)
                .responseId(a.getResponse() != null ? a.getResponse().getId() : null)
                .fileName(a.getFileName())
                .fileUrl(a.getFileUrl())
                .fileType(a.getFileType())
                .fileSizeKb(a.getFileSizeKb())
                .createdAt(a.getCreatedAt())
                .build();
    }
}