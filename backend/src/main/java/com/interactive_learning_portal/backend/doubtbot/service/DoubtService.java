/** Author name: Emireddy Roshini
 * ADDITIONAL PERFORMANCE CHANGES in this revision:
 *  6. getDoubtsByStudentAndSubjectName — uses findIdsByName (ID-only query) instead of
 *     findByName (full entity), skips redundant second subject fetch in toDTOList,
 *     passes subjectName directly from the already-known dropdown selection.
 *  7. getDoubtsBySubjectName — same findIdsByName optimization for teacher view.
 *  8. toDTOList / toDTOListTeacher — batch-fetch ALL question attachments for the
 *     entire doubt list in ONE query, group into a map, then pass per-doubt slice
 *     into buildDoubtDTO. Eliminates attachment N+1 (was 1 query per doubt row).
 *  9. buildDoubtDTO — accepts pre-built attachment list; skips DB call when provided.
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
import java.util.function.Function;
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
    // ═══════════════════════════════════════════════════════════

    public void verifyDoubtOwnership(Long doubtId, Long studentId) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doubt not found: " + doubtId));
        if (!doubt.getStudentId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this doubt");
        }
    }

    // ═══════════════════════════════════════════════════════════
    // CREATE — DOUBT
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO createDoubt(CreateDoubtRequest req) {
        if (!hasAccessToSubject(req.getStudentId(), req.getSubjectId())) {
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
    // CREATE — DOUBT ATTACHMENT
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToDoubt(Long doubtId, MultipartFile file) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));
        String url = fileStorageService.storeFile(file);
        DoubtAttachment attachment = new DoubtAttachment();
        attachment.setDoubt(doubt);
        attachment.setResponse(null);
        attachment.setFileUrl(url);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileType(file.getContentType());
        attachment.setFileSizeKb(file.getSize() / 1024);
        return toAttachmentDTO(attachmentRepository.save(attachment));
    }

    // ═══════════════════════════════════════════════════════════
    // READ — STUDENT list views
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudent(Long studentId) {
        List<Doubt> doubts = doubtRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        return toDTOList(doubts, studentId, null);
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudentAndSubject(Long studentId, Long subjectId) {
        List<Doubt> doubts = doubtRepository
                .findByStudentIdAndSubjectIdOrderByCreatedAtDesc(studentId, subjectId);
        // subjectId is known — look up name once, skip batch subject fetch inside toDTOList
        String subjectName = subjectRepository.findById(subjectId)
                .map(Subject::getName).orElse("");
        return toDTOList(doubts, studentId, subjectName);
    }

    /**
     * OPTIMIZED — called when student picks a subject name from the dropdown.
     * Changes vs previous version:
     *  - findIdsByName: ID-only JPQL query (hits idx_subjects_name), no entity mapping overhead.
     *  - subjectName passed directly into toDTOList so it is never fetched again inside the loop.
     */
    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsByStudentAndSubjectName(Long studentId, String subjectName) {
        // 1 query: IDs only, no entity hydration
        List<Long> subjectIds = subjectRepository.findIdsByName(subjectName);
        if (subjectIds.isEmpty()) return List.of();

        // 1 query: doubts for this student + subject group
        List<Doubt> doubts = doubtRepository.findByStudentIdAndSubjectIdIn(studentId, subjectIds);

        // subjectName is already known — pass it in, skip second subject DB call
        return toDTOList(doubts, studentId, subjectName);
    }

    // ═══════════════════════════════════════════════════════════
    // OPTIMIZED: GET ACCESSIBLE SUBJECTS WITH UNREAD COUNTS
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<SubjectWithUnreadDTO> getStudentAccessibleSubjectsWithUnread(Long studentId) {
        List<Long> subjectIds = getAccessibleSubjectIds(studentId);
        if (subjectIds.isEmpty()) return List.of();

        Map<Long, Subject> subjectMap = subjectRepository.findAllById(subjectIds)
                .stream().collect(Collectors.toMap(Subject::getId, Function.identity()));

        Map<Long, Long> unreadMap = doubtRepository
                .countUnreadPerSubject(studentId, subjectIds)
                .stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> ((Number) row[1]).longValue()
                ));

        return subjectIds.stream()
                .map(subjectMap::get)
                .filter(Objects::nonNull)
                .map(subject -> SubjectWithUnreadDTO.builder()
                        .subjectId(subject.getId())
                        .subjectName(subject.getName())
                        .unreadCount(unreadMap.getOrDefault(subject.getId(), 0L))
                        .build())
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // OPTIMIZED: SUBJECT DROPDOWN
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<SubjectDropdownDTO> getStudentSubjectDropdown(Long studentId) {
        List<Long> accessibleIds = getAccessibleSubjectIds(studentId);
        if (accessibleIds.isEmpty()) return List.of();

        Map<Long, Subject> subjectMap = subjectRepository.findAllById(accessibleIds)
                .stream().collect(Collectors.toMap(Subject::getId, Function.identity()));

        Map<String, List<Long>> nameToIds = new LinkedHashMap<>();
        for (Long subjectId : accessibleIds) {
            Subject s = subjectMap.get(subjectId);
            if (s != null) {
                nameToIds.computeIfAbsent(s.getName(), k -> new ArrayList<>()).add(subjectId);
            }
        }

        Map<Long, Long> unreadMap = doubtRepository
                .countUnreadPerSubject(studentId, accessibleIds)
                .stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> ((Number) row[1]).longValue()
                ));

        return nameToIds.entrySet().stream().map(entry -> {
            String name    = entry.getKey();
            List<Long> ids = entry.getValue();
            long unread    = ids.stream().mapToLong(id -> unreadMap.getOrDefault(id, 0L)).sum();
            return SubjectDropdownDTO.builder()
                    .subjectName(name)
                    .subjectIds(ids)
                    .unreadCount(unread)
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

    /**
     * OPTIMIZED — uses findIdsByName instead of findByName.
     * Subject name is already known (came from the request path), passed directly
     * into toDTOListTeacher to skip any further subject DB lookups.
     */
    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsBySubjectName(String subjectName, Doubt.DoubtStatus status) {
        List<Long> subjectIds = subjectRepository.findIdsByName(subjectName);
        if (subjectIds.isEmpty()) return List.of();
        List<Doubt> doubts = (status == null)
                ? doubtRepository.findBySubjectIdInOrderByCreatedAtDesc(subjectIds)
                : doubtRepository.findBySubjectIdInAndStatusOrderByCreatedAtDesc(subjectIds, status);
        return toDTOListTeacher(doubts, subjectName);
    }

    @Transactional(readOnly = true)
    public List<DoubtDTO> getDoubtsBySubjectId(Long subjectId, Doubt.DoubtStatus status) {
        List<Doubt> doubts = (status == null)
                ? doubtRepository.findBySubjectIdOrderByCreatedAtDesc(subjectId)
                : doubtRepository.findBySubjectIdAndStatusOrderByCreatedAtDesc(subjectId, status);
        String subjectName = subjectRepository.findById(subjectId)
                .map(Subject::getName).orElse("");
        return toDTOListTeacher(doubts, subjectName);
    }

    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsBySubjectName(String subjectName) {
        List<Long> subjectIds = subjectRepository.findIdsByName(subjectName);
        if (subjectIds.isEmpty()) return List.of();
        List<Long> studentIds = doubtRepository.findDistinctStudentIdsBySubjectIds(subjectIds);
        return studentIds.stream()
                .map(id -> { try { return studentService.getStudentById(id); } catch (Exception e) { return null; } })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // READ — SINGLE DOUBT (full detail with responses)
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
    // BATCH LIST HELPERS
    // ═══════════════════════════════════════════════════════════

    /**
     * Student list view converter.
     * @param knownSubjectName pass the name if already known (e.g. from dropdown selection)
     *                         to skip a batch subject DB lookup entirely.
     *                         Pass null to do a single batch findAllById for mixed subjects.
     *
     * ATTACHMENT N+1 FIX: fetches ALL question attachments for the full doubt list
     * in ONE query, groups them into a map by doubtId, then passes each doubt's
     * slice into buildDoubtDTO — zero per-row attachment queries.
     */
    private List<DoubtDTO> toDTOList(List<Doubt> doubts, Long studentId, String knownSubjectName) {
        if (doubts.isEmpty()) return List.of();

        // 1 query: student name (single student for student list views)
        String studentName = "", studentImage = "";
        try {
            StudentDTO student = studentService.getStudentById(studentId);
            studentName  = student.getFullName();
            studentImage = student.getProfileImageUrl();
        } catch (Exception ignored) {}

        // subject name map — skip entirely if name is already known
        Map<Long, String> subjectNameMap;
        if (knownSubjectName != null) {
            // name came from caller, no DB needed
            subjectNameMap = Collections.emptyMap();
        } else {
            // 1 query: batch fetch only distinct subject IDs present in this list
            Set<Long> subjectIdSet = doubts.stream().map(Doubt::getSubjectId).collect(Collectors.toSet());
            subjectNameMap = subjectRepository.findAllById(subjectIdSet)
                    .stream().collect(Collectors.toMap(Subject::getId, Subject::getName));
        }

        // 1 query: batch fetch ALL question attachments for ALL doubts in this list
        List<Long> doubtIds = doubts.stream().map(Doubt::getId).collect(Collectors.toList());
        Map<Long, List<DoubtAttachment>> attachmentMap = attachmentRepository
                .findQuestionAttachmentsByDoubtIds(doubtIds)
                .stream()
                .collect(Collectors.groupingBy(a -> a.getDoubt().getId()));

        final String sName  = studentName;
        final String sImage = studentImage;
        final String resolvedSubjectName = knownSubjectName; // effectively final for lambda

        return doubts.stream().map(d -> {
            String sbjName = resolvedSubjectName != null
                    ? resolvedSubjectName
                    : subjectNameMap.getOrDefault(d.getSubjectId(), "");
            List<DoubtAttachment> attachments = attachmentMap.getOrDefault(d.getId(), List.of());
            return buildDoubtDTO(d, sName, sImage, sbjName, false, attachments);
        }).collect(Collectors.toList());
    }

    /**
     * Teacher list view converter.
     * Same attachment batch optimization as toDTOList.
     */
    private List<DoubtDTO> toDTOListTeacher(List<Doubt> doubts, String knownSubjectName) {
        if (doubts.isEmpty()) return List.of();

        // batch resolve student names — one lookup per distinct student, not per row
        Set<Long> studentIds = doubts.stream().map(Doubt::getStudentId).collect(Collectors.toSet());
        Map<Long, StudentDTO> studentMap = new HashMap<>();
        for (Long sid : studentIds) {
            try { studentMap.put(sid, studentService.getStudentById(sid)); }
            catch (Exception ignored) {}
        }

        // 1 query: batch fetch ALL question attachments for entire list
        List<Long> doubtIds = doubts.stream().map(Doubt::getId).collect(Collectors.toList());
        Map<Long, List<DoubtAttachment>> attachmentMap = attachmentRepository
                .findQuestionAttachmentsByDoubtIds(doubtIds)
                .stream()
                .collect(Collectors.groupingBy(a -> a.getDoubt().getId()));

        return doubts.stream().map(d -> {
            StudentDTO st = studentMap.get(d.getStudentId());
            String name  = st != null ? st.getFullName()        : "";
            String image = st != null ? st.getProfileImageUrl() : "";
            List<DoubtAttachment> attachments = attachmentMap.getOrDefault(d.getId(), List.of());
            return buildDoubtDTO(d, name, image, knownSubjectName, false, attachments);
        }).collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // CONVERTERS
    // ═══════════════════════════════════════════════════════════

    /** Single-doubt detail (getDoubtById) — resolves everything fresh, includes responses */
    private DoubtDTO toDTO(Doubt d, boolean includeResponses) {
        String studentName = "", studentImage = "";
        try {
            StudentDTO student = studentService.getStudentById(d.getStudentId());
            studentName  = student.getFullName();
            studentImage = student.getProfileImageUrl();
        } catch (Exception ignored) {}

        String subjectName = subjectRepository.findById(d.getSubjectId())
                .map(Subject::getName).orElse("");

        // For single detail view, load attachments normally (already LEFT JOIN FETCHed on the doubt)
        List<DoubtAttachment> attachments = attachmentRepository
                .findByDoubtIdAndResponseIsNull(d.getId());

        return buildDoubtDTO(d, studentName, studentImage, subjectName, includeResponses, attachments);
    }

    /**
     * Core DTO builder — all data passed in, zero DB calls inside.
     * @param preloadedAttachments already-fetched attachments (from batch or single fetch).
     */
    private DoubtDTO buildDoubtDTO(Doubt d,
                                   String studentName,
                                   String studentImage,
                                   String subjectName,
                                   boolean includeResponses,
                                   List<DoubtAttachment> preloadedAttachments) {

        List<AttachmentDTO> attachmentDTOs = preloadedAttachments.stream()
                .map(this::toAttachmentDTO)
                .collect(Collectors.toList());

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