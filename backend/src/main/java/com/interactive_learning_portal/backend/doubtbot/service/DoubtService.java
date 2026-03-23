/**
 * Service layer for managing doubts/questions submitted by students and
 * their associated operations.
 *
 * Responsibilities:
 * - Creating and managing doubts submitted by students.
 * - Attaching files to doubts (question attachments) and responses.
 * - Reading doubts for students and teachers with support for
 *   filtering by subject, subject name, and status.
 * - Managing access control based on student purchases/subscriptions.
 * - Resolving doubts and marking them as resolved with timestamps.
 * - Fetching distinct student lists and subject lists for teachers.
 * - Counting unread teacher responses for notification badges.
 * - Scheduled cleanup of resolved doubts older than a specified period.
 *
 * Key operations:
 *
 * 1. Student-specific operations:
 *    - `createDoubt(CreateDoubtRequest req)`:
 *        Creates a new doubt for a student if they have access to the subject.
 *
 *    - `addAttachmentToDoubt(Long doubtId, MultipartFile file)`:
 *        Attaches a file to a student's doubt. Ownership is verified in controller.
 *
 *    - `getDoubtsByStudent(...)` / `getDoubtsByStudentAndSubject(...)` / `getDoubtsByStudentAndSubjectName(...)`:
 *        Fetch all doubts for a student optionally filtered by subject or subject name.
 *
 *    - `getStudentAccessibleSubjectsWithUnread(Long studentId)`:
 *        Returns all subjects accessible to a student with counts of unread teacher responses.
 *
 *    - `getStudentSubjectDropdown(Long studentId)`:
 *        Returns grouped subjects for dropdown display along with unread counts.
 *
 * 2. Teacher-specific operations:
 *    - `getDistinctSubjectNamesForTeacher()`:
 *        Returns all distinct subject names for teacher dashboards.
 *
 *    - `getDoubtsBySubjectName(...)` / `getDoubtsBySubjectId(...)`:
 *        Fetch doubts for a subject, optionally filtered by status.
 *
 *    - `getStudentsBySubjectName(String subjectName)`:
 *        Returns the list of students who have doubts in the given subject.
 *
 * 3. Single doubt operations:
 *    - `getDoubtById(Long doubtId)`:
 *        Fetch a doubt with attachments and mark unread teacher responses as read.
 *
 *    - `resolveDoubt(Long doubtId)`:
 *        Marks a doubt as resolved with timestamp and updates status.
 *
 * 4. Scheduler operations:
 *    - `deleteOldResolvedDoubts()`:
 *        Runs daily at 2 AM to delete resolved doubts older than 7 days.
 *
 * 5. Private helpers:
 *    - Access control:
 *        `getAccessibleSubjectIds`, `hasAccessToSubject` verify student access.
 *
 *    - Ownership check:
 *        `verifyDoubtOwnership` ensures students can only modify their own doubts.
 *
 *    - Converters:
 *        `toDTO(Doubt)`, `toResponseDTO(DoubtResponse)`, `toAttachmentDTO(DoubtAttachment)`
 *        transform entities into their respective DTOs for API responses, including
 *        resolving student/teacher names and fetching attachments.
 *
 * Notes:
 * - Uses a unified attachment table where `response_id` distinguishes between question and response attachments.
 * - Uses `@Transactional` for create/update operations and `@Transactional(readOnly = true)` for read-only operations.
 * - Logging included for key creation and scheduled cleanup events.
 */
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
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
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
    // PRIVATE HELPERS — purchase access
    // ═══════════════════════════════════════════════════════════

    private List<Long> getAccessibleSubjectIds(Long studentId) {
        List<Long> ids = new ArrayList<>();
        ids.addAll(purchaseRepository.findDirectSubjectIdsByStudentId(studentId));
        ids.addAll(purchaseRepository.findBundleSubjectIdsByStudentId(studentId));
        return ids.stream().distinct().collect(Collectors.toList());
    }

    private boolean hasAccessToSubject(Long studentId, Long subjectId) {
        return purchaseRepository.hasDirectAccessToSubject(studentId, subjectId) > 0
                || purchaseRepository.hasBundleAccessToSubject(studentId, subjectId) > 0;
    }

    // ═══════════════════════════════════════════════════════════
    // OWNERSHIP CHECK
    // Throws 403 if the doubt does not belong to the given student.
    // Called by the controller before allowing attachment uploads.
    // ═══════════════════════════════════════════════════════════

    public void verifyDoubtOwnership(Long doubtId, Long studentId) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doubt not found: " + doubtId));

        if (!doubt.getStudentId().equals(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You do not own this doubt");
        }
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
    // Ownership is verified in the controller BEFORE this is called.
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToDoubt(Long doubtId, MultipartFile file) {

        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        // storeFile() now returns "/api/files/<uuid>.ext" — usable directly by frontend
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

    // GET /api/doubts/my/accessible-subjects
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
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    // GET /api/doubts/my/subject-dropdown
    @Transactional(readOnly = true)
    public List<SubjectDropdownDTO> getStudentSubjectDropdown(Long studentId) {

        List<Long> accessibleIds = getAccessibleSubjectIds(studentId);
        if (accessibleIds.isEmpty()) return List.of();

        Map<String, List<Long>> nameToIds = new LinkedHashMap<>();
        for (Long subjectId : accessibleIds) {
            subjectRepository.findById(subjectId).ifPresent(subject ->
                    nameToIds.computeIfAbsent(subject.getName(), k -> new ArrayList<>()).add(subjectId)
            );
        }

        return nameToIds.entrySet().stream().map(entry -> {
            String name    = entry.getKey();
            List<Long> ids = entry.getValue();
            Long unread    = doubtRepository.countUnreadTeacherResponsesByStudentAndSubjects(studentId, ids);

            return SubjectDropdownDTO.builder()
                    .subjectName(name)
                    .subjectIds(ids)
                    .unreadCount(unread != null ? unread : 0L)
                    .build();
        }).collect(Collectors.toList());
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
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // READ — SINGLE DOUBT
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
    // SCHEDULER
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

        List<AttachmentDTO> attachmentDTOs = attachmentRepository
                .findByDoubtIdAndResponseIsNull(d.getId())
                .stream().map(this::toAttachmentDTO).collect(Collectors.toList());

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