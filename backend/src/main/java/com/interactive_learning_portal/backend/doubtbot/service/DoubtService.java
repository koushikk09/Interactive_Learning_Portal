package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.authnotes.dto.StudentDTO;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseBundleRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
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

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtService {

    private final DoubtRepository             doubtRepository;
    private final DoubtAttachmentRepository   attachmentRepository;
    private final DoubtResponseRepository     responseRepository;
    private final StudentPurchaseRepository   purchaseRepository;
    private final CourseRepository            courseRepository;
    private final CourseBundleRepository      bundleRepository;
    private final SubjectRepository           subjectRepository;
    private final StudentService              studentService;
    private final TeacherService              teacherService;

    @PersistenceContext
    private EntityManager entityManager;

    // ═══════════════════════════════════════════════════════════
    // DROPDOWN — STUDENT SIDE
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<CourseDropdownDTO> getEnrolledCoursesForStudent(Long studentId) {
        return purchaseRepository.findActivePurchasesWithCourse(studentId)
                .stream()
                .map(sp -> {
                    Course c = sp.getCourse();
                    return CourseDropdownDTO.builder()
                            .courseId(c.getId())
                            .courseTitle(c.getTitle())
                            .thumbnailUrl(c.getThumbnailUrl())
                            .build();
                })
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(CourseDropdownDTO::getCourseId,
                                Function.identity(), (a, b) -> a, LinkedHashMap::new),
                        m -> new ArrayList<>(m.values())));
    }

    @Transactional(readOnly = true)
    public List<SubjectDropdownDTO> getSubjectsForStudentCourse(Long studentId, Long courseId) {
        List<Subject> subjects = resolveSubjectsForCourse(courseId);
        if (subjects.isEmpty()) return List.of();

        Map<Long, Long> unreadMap = buildUnreadMap(studentId, courseId);

        return subjects.stream().map(s -> SubjectDropdownDTO.builder()
                .subjectId(s.getId())
                .subjectName(s.getName())
                .unreadCount(unreadMap.getOrDefault(s.getId(), 0L))
                .build()).collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // DROPDOWN — TEACHER SIDE
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<CourseDropdownDTO> getAssignedCoursesForTeacher(Long teacherId) {
        // BUG FIX: use native query to bypass @Where(is_deleted=false) and is_active filter
        // so teachers always see their assigned courses regardless of those flags
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(
                        "SELECT id, title, thumbnail_url FROM courses WHERE teacher_id = :tid AND is_deleted = 0")
                .setParameter("tid", teacherId)
                .getResultList();

        return rows.stream().map(r -> CourseDropdownDTO.builder()
                .courseId(((Number) r[0]).longValue())
                .courseTitle((String) r[1])
                .thumbnailUrl((String) r[2])
                .build()).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SubjectDropdownDTO> getSubjectsForTeacherCourse(Long courseId) {
        return resolveSubjectsForCourse(courseId).stream()
                .map(s -> SubjectDropdownDTO.builder()
                        .subjectId(s.getId())
                        .subjectName(s.getName())
                        .unreadCount(0L)
                        .build())
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // PRIVATE: resolve subjects for any course (single or bundle)
    // ═══════════════════════════════════════════════════════════

    /**
     * BUG FIX for combo courses:
     * courseRepository.findAllById() is filtered by @Where(is_deleted=false) on Course entity.
     * For bundle/combo courses the included child courses may have is_active=false or be
     * soft-deleted, which caused them to be silently excluded and return no subjects.
     *
     * Fix: use a native SQL query via EntityManager to fetch subject_id directly from the
     * courses table bypassing Hibernate's @Where filter, then load Subject entities by those IDs.
     */
    private List<Subject> resolveSubjectsForCourse(Long courseId) {
        // First check if this course has a direct subject (single-subject course)
        @SuppressWarnings("unchecked")
        List<Object[]> courseRow = entityManager.createNativeQuery(
                        "SELECT subject_id FROM courses WHERE id = :id")
                .setParameter("id", courseId)
                .getResultList();

        if (courseRow.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + courseId);
        }

        Object subjectIdRaw = courseRow.get(0)[0];

        if (subjectIdRaw != null) {
            // Single-subject course — load subject directly
            Long subjectId = ((Number) subjectIdRaw).longValue();
            return subjectRepository.findById(subjectId)
                    .map(List::of)
                    .orElse(List.of());
        }

        // Bundle course — expand via course_bundles using native query (bypasses @Where)
        @SuppressWarnings("unchecked")
        List<Object[]> bundleRows = entityManager.createNativeQuery(
                        "SELECT c.subject_id FROM course_bundles cb " +
                                "JOIN courses c ON c.id = cb.included_course_id " +
                                "WHERE cb.bundle_course_id = :bundleId AND c.subject_id IS NOT NULL")
                .setParameter("bundleId", courseId)
                .getResultList();

        if (bundleRows.isEmpty()) return List.of();

        List<Long> subjectIds = bundleRows.stream()
                .map(r -> ((Number) r[0]).longValue())
                .distinct()
                .collect(Collectors.toList());

        return subjectRepository.findAllById(subjectIds);
    }

    // ═══════════════════════════════════════════════════════════
    // CREATE DOUBT
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO createDoubt(CreateDoubtRequest req) {
        Doubt doubt = new Doubt();
        doubt.setStudentId(req.getStudentId());
        doubt.setCourseId(req.getCourseId());
        doubt.setSubjectId(req.getSubjectId());
        doubt.setChapterId(req.getChapterId());
        doubt.setTopicId(req.getTopicId());
        doubt.setTitle(req.getTitle());
        doubt.setQuestionText(req.getQuestionText());
        Doubt saved = doubtRepository.save(doubt);
        log.info("Doubt created id={} student={} course={}", saved.getId(), saved.getStudentId(), saved.getCourseId());
        return toDTO(saved, false);
    }

    // ═══════════════════════════════════════════════════════════
    // OWNERSHIP CHECK
    // ═══════════════════════════════════════════════════════════

    public void verifyDoubtOwnership(Long doubtId, Long studentId) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Doubt not found: " + doubtId));
        if (!doubt.getStudentId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this doubt");
        }
    }

    // ═══════════════════════════════════════════════════════════
    // ADD ATTACHMENT (blob storage)
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToDoubt(Long doubtId, MultipartFile file) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Doubt not found: " + doubtId));
        return toAttachmentDTO(attachmentRepository.save(buildAttachment(doubt, null, file)));
    }

    @Transactional
    public AttachmentDTO addAttachmentToResponse(Long responseId, MultipartFile file) {
        DoubtResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Response not found: " + responseId));
        return toAttachmentDTO(attachmentRepository.save(
                buildAttachment(response.getDoubt(), response, file)));
    }

    private DoubtAttachment buildAttachment(Doubt doubt, DoubtResponse response, MultipartFile file) {
        try {
            DoubtAttachment att = new DoubtAttachment();
            att.setDoubt(doubt);
            att.setResponse(response);
            att.setFileName(file.getOriginalFilename());
            att.setMimeType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
            att.setImageData(file.getBytes());
            att.setFileSizeKb(file.getSize() / 1024);
            return att;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file: " + e.getMessage(), e);
        }
    }

    // ═══════════════════════════════════════════════════════════
    // READ — STUDENT LIST
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<DoubtDTO> getStudentDoubtsBySubject(
            Long studentId, Long courseId, Long subjectId, Doubt.DoubtStatus status) {
        List<Doubt> doubts = doubtRepository
                .findByStudentCourseSubjectStatus(studentId, courseId, subjectId, status);
        return toDTOListStudent(doubts, studentId);
    }

    // ═══════════════════════════════════════════════════════════
    // READ — TEACHER LIST
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<DoubtDTO> getTeacherDoubtsBySubject(
            Long teacherId, Long courseId, Long subjectId, Doubt.DoubtStatus status) {

        // Verify this course is actually assigned to this teacher (native to bypass @Where)
        @SuppressWarnings("unchecked")
        List<Object[]> check = entityManager.createNativeQuery(
                        "SELECT id FROM courses WHERE id = :cid AND teacher_id = :tid AND is_deleted = 0")
                .setParameter("cid", courseId)
                .setParameter("tid", teacherId)
                .getResultList();

        if (check.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This course is not assigned to you");
        }

        List<Long> courseIds = resolveAllCourseIds(courseId);
        List<Doubt> doubts = doubtRepository.findBySubjectAndCourseIds(subjectId, courseIds, status);
        return toDTOListTeacher(doubts);
    }

    // ═══════════════════════════════════════════════════════════
    // READ — SINGLE DOUBT DETAIL
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO getDoubtById(Long doubtId) {
        Doubt doubt = doubtRepository.findByIdWithAttachments(doubtId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Doubt not found: " + doubtId));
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Doubt not found: " + doubtId));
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
    // PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════

    /**
     * For a bundle course, collect its own id + all included child course ids.
     * Uses native query to bypass @Where filter on Course entity.
     */
    private List<Long> resolveAllCourseIds(Long courseId) {
        List<Long> ids = new ArrayList<>();
        ids.add(courseId);
        @SuppressWarnings("unchecked")
        List<Object[]> childRows = entityManager.createNativeQuery(
                        "SELECT included_course_id FROM course_bundles WHERE bundle_course_id = :bid")
                .setParameter("bid", courseId)
                .getResultList();
        childRows.forEach(r -> ids.add(((Number) r[0]).longValue()));
        return ids;
    }

    private Map<Long, Long> buildUnreadMap(Long studentId, Long courseId) {
        return doubtRepository.countUnreadPerSubjectInCourse(studentId, courseId)
                .stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> ((Number) row[1]).longValue()));
    }

    // ═══════════════════════════════════════════════════════════
    // LIST CONVERTERS (batch-optimized, zero N+1)
    // ═══════════════════════════════════════════════════════════

    private List<DoubtDTO> toDTOListStudent(List<Doubt> doubts, Long studentId) {
        if (doubts.isEmpty()) return List.of();

        String studentName = "", studentImage = "";
        try {
            StudentDTO s = studentService.getStudentById(studentId);
            studentName  = s.getFullName();
            studentImage = s.getProfileImageUrl();
        } catch (Exception ignored) {}

        Set<Long> subjectIds = doubts.stream().map(Doubt::getSubjectId).collect(Collectors.toSet());
        Map<Long, String> subjectNameMap = subjectRepository.findAllById(subjectIds)
                .stream().collect(Collectors.toMap(Subject::getId, Subject::getName));

        Set<Long> courseIds = doubts.stream().map(Doubt::getCourseId).collect(Collectors.toSet());
        Map<Long, String> courseTitleMap = loadCourseTitlesNative(courseIds);

        List<Long> doubtIds = doubts.stream().map(Doubt::getId).collect(Collectors.toList());
        Map<Long, List<DoubtAttachment>> attachMap = batchLoadAttachments(doubtIds);

        final String sName  = studentName;
        final String sImage = studentImage;

        return doubts.stream().map(d -> buildDoubtDTO(
                d, sName, sImage,
                courseTitleMap.getOrDefault(d.getCourseId(), ""),
                subjectNameMap.getOrDefault(d.getSubjectId(), ""),
                false,
                attachMap.getOrDefault(d.getId(), List.of())
        )).collect(Collectors.toList());
    }

    private List<DoubtDTO> toDTOListTeacher(List<Doubt> doubts) {
        if (doubts.isEmpty()) return List.of();

        Set<Long> studentIds = doubts.stream().map(Doubt::getStudentId).collect(Collectors.toSet());
        Map<Long, StudentDTO> studentMap = new HashMap<>();
        for (Long sid : studentIds) {
            try { studentMap.put(sid, studentService.getStudentById(sid)); }
            catch (Exception ignored) {}
        }

        Set<Long> subjectIds = doubts.stream().map(Doubt::getSubjectId).collect(Collectors.toSet());
        Map<Long, String> subjectNameMap = subjectRepository.findAllById(subjectIds)
                .stream().collect(Collectors.toMap(Subject::getId, Subject::getName));

        Set<Long> courseIds = doubts.stream().map(Doubt::getCourseId).collect(Collectors.toSet());
        Map<Long, String> courseTitleMap = loadCourseTitlesNative(courseIds);

        List<Long> doubtIds = doubts.stream().map(Doubt::getId).collect(Collectors.toList());
        Map<Long, List<DoubtAttachment>> attachMap = batchLoadAttachments(doubtIds);

        return doubts.stream().map(d -> {
            StudentDTO st = studentMap.get(d.getStudentId());
            return buildDoubtDTO(
                    d,
                    st != null ? st.getFullName()        : "",
                    st != null ? st.getProfileImageUrl() : "",
                    courseTitleMap.getOrDefault(d.getCourseId(), ""),
                    subjectNameMap.getOrDefault(d.getSubjectId(), ""),
                    false,
                    attachMap.getOrDefault(d.getId(), List.of())
            );
        }).collect(Collectors.toList());
    }

    /**
     * Load course titles using native SQL — bypasses @Where(is_deleted=false)
     * so even soft-deleted or inactive courses get their title resolved in list views.
     */
    private Map<Long, String> loadCourseTitlesNative(Set<Long> courseIds) {
        if (courseIds.isEmpty()) return Map.of();
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(
                        "SELECT id, title FROM courses WHERE id IN (:ids)")
                .setParameter("ids", courseIds)
                .getResultList();
        Map<Long, String> map = new HashMap<>();
        rows.forEach(r -> map.put(((Number) r[0]).longValue(), (String) r[1]));
        return map;
    }

    private Map<Long, List<DoubtAttachment>> batchLoadAttachments(List<Long> doubtIds) {
        return attachmentRepository.findQuestionAttachmentsByDoubtIds(doubtIds)
                .stream()
                .collect(Collectors.groupingBy(a -> a.getDoubt().getId()));
    }

    // ═══════════════════════════════════════════════════════════
    // CORE DTO BUILDERS
    // ═══════════════════════════════════════════════════════════

    private DoubtDTO toDTO(Doubt d, boolean includeResponses) {
        String studentName = "", studentImage = "";
        try {
            StudentDTO s = studentService.getStudentById(d.getStudentId());
            studentName  = s.getFullName();
            studentImage = s.getProfileImageUrl();
        } catch (Exception ignored) {}

        String subjectName = subjectRepository.findById(d.getSubjectId())
                .map(Subject::getName).orElse("");

        Map<Long, String> titleMap = loadCourseTitlesNative(Set.of(d.getCourseId()));
        String courseTitle = titleMap.getOrDefault(d.getCourseId(), "");

        List<DoubtAttachment> atts = attachmentRepository.findByDoubtIdAndResponseIsNull(d.getId());
        return buildDoubtDTO(d, studentName, studentImage, courseTitle, subjectName, includeResponses, atts);
    }

    private DoubtDTO buildDoubtDTO(Doubt d,
                                   String studentName,
                                   String studentImage,
                                   String courseTitle,
                                   String subjectName,
                                   boolean includeResponses,
                                   List<DoubtAttachment> preloadedAttachments) {

        List<AttachmentDTO> attDTOs = preloadedAttachments.stream()
                .map(this::toAttachmentDTO).collect(Collectors.toList());

        List<DoubtResponseDTO> responseDTOs = null;
        if (includeResponses) {
            responseDTOs = responseRepository.findByDoubtIdWithAttachments(d.getId())
                    .stream().map(this::toResponseDTO).collect(Collectors.toList());
        }

        return DoubtDTO.builder()
                .id(d.getId())
                .studentId(d.getStudentId())
                .studentName(studentName)
                .studentImageUrl(studentImage)
                .courseId(d.getCourseId())
                .courseTitle(courseTitle)
                .subjectId(d.getSubjectId())
                .subjectName(subjectName)
                .chapterId(d.getChapterId())
                .topicId(d.getTopicId())
                .title(d.getTitle())
                .questionText(d.getQuestionText())
                .status(d.getStatus())
                .resolved(d.getResolved())
                .resolvedAt(d.getResolvedAt())
                .attachments(attDTOs)
                .responses(responseDTOs)
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }

    private DoubtResponseDTO toResponseDTO(DoubtResponse r) {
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
                ? java.util.Base64.getEncoder().encodeToString(a.getImageData())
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