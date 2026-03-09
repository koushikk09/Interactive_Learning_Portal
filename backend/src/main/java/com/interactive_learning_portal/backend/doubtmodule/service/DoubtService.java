package com.interactive_learning_portal.backend.doubtmodule.service;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.ChapterRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.TopicRepository;
import com.interactive_learning_portal.backend.doubtmodule.dto.*;
import com.interactive_learning_portal.backend.doubtmodule.entity.*;
import com.interactive_learning_portal.backend.doubtmodule.repository.DoubtAttachmentRepository;
import com.interactive_learning_portal.backend.doubtmodule.repository.DoubtRepository;
import com.interactive_learning_portal.backend.doubtmodule.repository.DoubtResponseRepository;
import com.interactive_learning_portal.backend.payment.entity.StudentPurchase;
import com.interactive_learning_portal.backend.payment.repository.StudentPurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoubtService {

    private final DoubtRepository doubtRepository;
    private final DoubtResponseRepository responseRepository;
    private final DoubtAttachmentRepository attachmentRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;
    private final ChapterRepository chapterRepository;
    private final StudentPurchaseRepository purchaseRepository;

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Post a new doubt
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a new doubt after verifying the student has purchased the course.
     * The purchase check covers direct purchase AND bundle purchase:
     *   StudentPurchaseRepository.findActiveAccessForCourse() handles both cases.
     */
    @Transactional
    public DoubtResponseDTO postDoubt(DoubtRequestDTO req) {

        // 1. Verify student exists
        Student student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found: " + req.getStudentId()));

        // 2. Verify course exists
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found: " + req.getCourseId()));

        // 3. ACCESS GATE — student must have an active purchase for this course
        boolean hasAccess = !purchaseRepository
                .findActiveAccessForCourse(req.getStudentId(), req.getCourseId())
                .isEmpty();
        if (!hasAccess) {
            throw new RuntimeException(
                    "Access denied: You have not purchased course '" + course.getTitle() + "'"
            );
        }

        // 4. Load subject
        Subject subject = subjectRepository.findById(req.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found: " + req.getSubjectId()));

        // 5. Build entity
        Doubt doubt = new Doubt();
        doubt.setStudent(student);
        doubt.setCourse(course);
        doubt.setSubject(subject);
        doubt.setTitle(req.getTitle());
        doubt.setQuestionText(req.getQuestionText());
        doubt.setStatus(DoubtStatus.OPEN);

        if (req.getChapterId() != null) {
            chapterRepository.findById(req.getChapterId())
                    .ifPresent(doubt::setChapter);
        }
        if (req.getTopicId() != null) {
            topicRepository.findById(req.getTopicId())
                    .ifPresent(doubt::setTopic);
        }

        Doubt saved = doubtRepository.save(doubt);
        return toDetailDTO(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Attach a file to a doubt
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public Map<String, Object> uploadAttachment(Long doubtId, MultipartFile file) throws IOException {

        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        String filename = saveFile(file, "doubt-attachments");

        DoubtAttachment attachment = new DoubtAttachment();
        attachment.setDoubt(doubt);
        attachment.setFileUrl("/api/doubts/files/download/" + filename);
        attachment.setFileType(file.getContentType());
        attachment.setFileSizeKb((int) (file.getSize() / 1024));
        attachmentRepository.save(attachment);

        Map<String, Object> result = new HashMap<>();
        result.put("attachmentId", attachment.getId());
        result.put("fileUrl", attachment.getFileUrl());
        result.put("fileType", attachment.getFileType());
        result.put("fileSizeKb", attachment.getFileSizeKb());
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Get all my doubts
    // ─────────────────────────────────────────────────────────────────────────

    public List<DoubtSummaryDTO> getMyDoubts(Long studentId) {
        return doubtRepository
                .findByStudentIdAndIsActiveTrueOrderByCreatedAtDesc(studentId)
                .stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Get my doubts filtered by subject name
    // ─────────────────────────────────────────────────────────────────────────

    public List<DoubtSummaryDTO> getMyDoubtsBySubjectName(Long studentId, String subjectName) {
        return doubtRepository
                .findByStudentIdAndSubjectName(studentId, subjectName)
                .stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Get detail + mark teacher responses as read
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public DoubtResponseDTO getDoubtDetail(Long doubtId) {

        Doubt doubt = doubtRepository.findByIdWithDetails(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        // Auto-mark all teacher responses as read
        responseRepository.markAllAsRead(doubtId, ResponderRole.TEACHER);

        return toDetailDTO(doubt);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Get unread response count (notification badge)
    // ─────────────────────────────────────────────────────────────────────────

    public Long getUnreadCount(Long studentId) {
        return doubtRepository.countUnreadResponsesForStudent(studentId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT/TEACHER — Post a reply (follow-up or answer)
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public DoubtResponseDTO.ResponseThreadDTO postReply(ReplyRequestDTO req,
                                                        List<MultipartFile> files) throws IOException {

        Doubt doubt = doubtRepository.findById(req.getDoubtId())
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + req.getDoubtId()));

        ResponderRole role = ResponderRole.valueOf(req.getResponderRole());

        DoubtResponse response = new DoubtResponse();
        response.setDoubt(doubt);
        response.setResponderId(req.getResponderId());
        response.setResponderRole(role);
        response.setResponseText(req.getResponseText());
        response.setRelatedVideoId(req.getRelatedVideoId());
        response.setIsRead(false);

        DoubtResponse saved = responseRepository.save(response);

        // Attach files if any (teacher uploads)
        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String filename = saveFile(file, "response-attachments");
                    com.interactive_learning_portal.backend.doubtmodule.entity.DoubtResponseAttachment att =
                            new com.interactive_learning_portal.backend.doubtmodule.entity.DoubtResponseAttachment();
                    att.setResponse(saved);
                    att.setFileUrl("/api/doubts/files/download/" + filename);
                    att.setFileType(file.getContentType());
                    att.setFileSizeKb((int) (file.getSize() / 1024));
                    saved.getAttachments().add(att);
                }
            }
            responseRepository.save(saved);
        }

        // If teacher replied → mark doubt as RESPONDED
        if (role == ResponderRole.TEACHER && doubt.getStatus() == DoubtStatus.OPEN) {
            doubt.setStatus(DoubtStatus.RESPONDED);
            doubtRepository.save(doubt);
        }

        return toThreadDTO(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Mark a doubt as resolved
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public DoubtSummaryDTO resolveDoubt(Long doubtId) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));
        doubt.setStatus(DoubtStatus.RESOLVED);
        doubt.setResolved(true);
        doubt.setResolvedAt(LocalDateTime.now());
        return toSummaryDTO(doubtRepository.save(doubt));
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Rate a teacher's response as helpful/not
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public void rateResponse(Long responseId, boolean isHelpful) {
        DoubtResponse r = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found: " + responseId));
        r.setIsHelpful(isHelpful);
        responseRepository.save(r);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TEACHER — Get all doubts in a subject (optionally by status)
    // ─────────────────────────────────────────────────────────────────────────

    public List<DoubtSummaryDTO> getDoubtsBySubjectForTeacher(String subjectName, String statusStr) {
        DoubtStatus status = (statusStr != null && !statusStr.isBlank())
                ? DoubtStatus.valueOf(statusStr.toUpperCase())
                : null;
        return doubtRepository.findBySubjectName(subjectName, status)
                .stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TEACHER — Student summary list for a subject
    // ─────────────────────────────────────────────────────────────────────────

    public List<Map<String, Object>> getStudentSummaryForSubject(String subjectName) {
        return doubtRepository.findStudentSummaryBySubjectName(subjectName)
                .stream()
                .map(row -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("studentId",   row[0]);
                    m.put("studentName", row[1]);
                    m.put("doubtCount",  row[2]);
                    return m;
                })
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TEACHER — A specific student's doubts in a subject
    // ─────────────────────────────────────────────────────────────────────────

    public List<DoubtSummaryDTO> getStudentDoubtsBySubjectForTeacher(Long studentId, String subjectName) {
        return doubtRepository.findByStudentIdAndSubjectNameForTeacher(studentId, subjectName)
                .stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  STUDENT — Get subjects accessible for doubt-posting
    //  (derived from active purchases, including bundle-included courses)
    // ─────────────────────────────────────────────────────────────────────────

    public List<StudentSubjectDTO> getAccessibleSubjectsForStudent(Long studentId) {

        List<StudentPurchase> purchases = purchaseRepository.findAllActiveByStudentId(studentId);

        // Collect all accessible course IDs (direct + bundle members)
        Set<Long> accessibleCourseIds = new HashSet<>();
        for (StudentPurchase sp : purchases) {
            accessibleCourseIds.add(sp.getCourse().getId());
        }

        // Build subject list from those courses — deduplicate by subject name
        Map<String, StudentSubjectDTO> seen = new LinkedHashMap<>();
        for (StudentPurchase sp : purchases) {
            Course c = sp.getCourse();
            Subject s = c.getSubject();
            if (s == null) continue; // bundle courses have no subject

            seen.putIfAbsent(s.getName().toLowerCase(), buildSubjectDTO(s, c));
        }

        return new ArrayList<>(seen.values());
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  FILE STORAGE  (shared by doubt upload and response upload)
    // ─────────────────────────────────────────────────────────────────────────

    private String saveFile(MultipartFile file, String subfolder) throws IOException {
        Path uploadPath = Paths.get("uploads", subfolder);
        Files.createDirectories(uploadPath);
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Files.copy(file.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        return filename;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MAPPING HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    private DoubtSummaryDTO toSummaryDTO(Doubt d) {
        DoubtSummaryDTO dto = new DoubtSummaryDTO();
        dto.setId(d.getId());
        dto.setTitle(d.getTitle());
        dto.setSubjectName(d.getSubject().getName());
        dto.setCourseTitle(d.getCourse().getTitle());
        dto.setStatus(d.getStatus());
        dto.setCreatedAt(d.getCreatedAt());
        // check if any teacher response is unread
        boolean hasUnread = d.getResponses() != null && d.getResponses().stream()
                .anyMatch(r -> r.getResponderRole() == ResponderRole.TEACHER && Boolean.FALSE.equals(r.getIsRead()));
        dto.setHasUnread(hasUnread);
        return dto;
    }

    private DoubtResponseDTO toDetailDTO(Doubt d) {
        DoubtResponseDTO dto = new DoubtResponseDTO();
        dto.setId(d.getId());
        dto.setStudentId(d.getStudent().getId());
        dto.setStudentName(d.getStudent().getUser().getFullName());
        dto.setSubjectId(d.getSubject().getId());
        dto.setSubjectName(d.getSubject().getName());
        dto.setCourseId(d.getCourse().getId());
        dto.setCourseTitle(d.getCourse().getTitle());
        dto.setTitle(d.getTitle());
        dto.setQuestionText(d.getQuestionText());
        dto.setStatus(d.getStatus());
        dto.setCreatedAt(d.getCreatedAt());
        dto.setResolvedAt(d.getResolvedAt());

        if (d.getChapter() != null) {
            dto.setChapterId(d.getChapter().getId());
            dto.setChapterName(d.getChapter().getName());
        }
        if (d.getTopic() != null) {
            dto.setTopicId(d.getTopic().getId());
            dto.setTopicName(d.getTopic().getName());
        }

        dto.setAttachments(
                d.getAttachments().stream().map(a -> {
                    DoubtResponseDTO.AttachmentDTO att = new DoubtResponseDTO.AttachmentDTO();
                    att.setId(a.getId());
                    att.setFileUrl(a.getFileUrl());
                    att.setFileType(a.getFileType());
                    att.setFileSizeKb(a.getFileSizeKb());
                    return att;
                }).collect(Collectors.toList())
        );

        dto.setResponses(
                d.getResponses() == null ? List.of() :
                        d.getResponses().stream().map(this::toThreadDTO).collect(Collectors.toList())
        );

        return dto;
    }

    private DoubtResponseDTO.ResponseThreadDTO toThreadDTO(DoubtResponse r) {
        DoubtResponseDTO.ResponseThreadDTO t = new DoubtResponseDTO.ResponseThreadDTO();
        t.setId(r.getId());
        t.setResponderId(r.getResponderId());
        t.setResponderRole(r.getResponderRole().name());
        t.setResponseText(r.getResponseText());
        t.setRelatedVideoId(r.getRelatedVideoId());
        t.setIsHelpful(r.getIsHelpful());
        t.setIsRead(r.getIsRead());
        t.setCreatedAt(r.getCreatedAt());
        t.setAttachments(
                r.getAttachments() == null ? List.of() :
                        r.getAttachments().stream().map(a -> {
                            DoubtResponseDTO.AttachmentDTO att = new DoubtResponseDTO.AttachmentDTO();
                            att.setId(a.getId());
                            att.setFileUrl(a.getFileUrl());
                            att.setFileType(a.getFileType());
                            att.setFileSizeKb(a.getFileSizeKb());
                            return att;
                        }).collect(Collectors.toList())
        );
        return t;
    }

    private StudentSubjectDTO buildSubjectDTO(Subject s, Course c) {
        StudentSubjectDTO dto = new StudentSubjectDTO();
        dto.setSubjectId(s.getId());
        dto.setSubjectName(s.getName());
        dto.setExamId(s.getExam().getId());
        dto.setExamName(s.getExam().getName());
        dto.setCourseId(c.getId());
        dto.setCourseTitle(c.getTitle());
        return dto;
    }
}