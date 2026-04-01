package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.authnotes.dto.StudentDTO;
import com.interactive_learning_portal.backend.authnotes.dto.TeacherDTO;
import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.doubtbot.dto.*;
import com.interactive_learning_portal.backend.doubtbot.entity.*;
import com.interactive_learning_portal.backend.doubtbot.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtService {

    private final DoubtRepository doubtRepository;
    private final DoubtAttachmentRepository attachmentRepository;
    private final DoubtResponseRepository responseRepository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final StudentService studentService;
    private final TeacherService teacherService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    // ═══════════════════════════════════════════════════════════
    // STUDENT: Get Enrolled Courses
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<CourseDropdownDTO> getStudentCourses(Long studentId) {
        List<Course> courses = courseRepository.findActiveCoursesByStudentId(studentId);

        return courses.stream().map(course -> {
            List<Subject> subjects = getSubjectsForCourse(course);
            List<SubjectDropdownDTO> subjectDTOs = subjects.stream()
                    .map(subject -> SubjectDropdownDTO.builder()
                            .subjectId(subject.getId())
                            .subjectName(subject.getName())
                            .subjectIds(List.of(subject.getId()))
                            .unreadCount(0L)
                            .build())
                    .collect(Collectors.toList());

            return CourseDropdownDTO.builder()
                    .courseId(course.getId())
                    .courseTitle(course.getTitle())
                    .courseType(course.getSubject() == null ? "BUNDLE" : "DIRECT")
                    .subjects(subjectDTOs)
                    .build();
        }).collect(Collectors.toList());
    }

    private List<Subject> getSubjectsForCourse(Course course) {
        if (course.getSubject() != null) {
            // Direct course with single subject
            return List.of(course.getSubject());
        } else {
            // Bundle course - get subjects from included courses
            List<Course> childCourses = courseRepository.findBundleCoursesByChildCourse(course.getId());
            return childCourses.stream()
                    .map(Course::getSubject)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
        }
    }

    // ═══════════════════════════════════════════════════════════
    // TEACHER: Get Assigned Courses
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<CourseDropdownDTO> getTeacherCourses(Long teacherId) {
        List<Course> courses = courseRepository.findActiveCoursesByTeacherId(teacherId);

        return courses.stream().map(course -> {
            List<Subject> subjects = getSubjectsForCourse(course);
            List<SubjectDropdownDTO> subjectDTOs = subjects.stream()
                    .map(subject -> SubjectDropdownDTO.builder()
                            .subjectId(subject.getId())
                            .subjectName(subject.getName())
                            .subjectIds(List.of(subject.getId()))
                            .unreadCount(0L)
                            .build())
                    .collect(Collectors.toList());

            return CourseDropdownDTO.builder()
                    .courseId(course.getId())
                    .courseTitle(course.getTitle())
                    .courseType(course.getSubject() == null ? "BUNDLE" : "DIRECT")
                    .subjects(subjectDTOs)
                    .build();
        }).collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // STUDENT: Get Doubts with Filters
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public Page<DoubtDTO> getStudentDoubts(Long studentId, DoubtSearchDTO searchDTO) {
        Pageable pageable = PageRequest.of(
                searchDTO.getPage() != null ? searchDTO.getPage() : 0,
                searchDTO.getSize() != null ? searchDTO.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        LocalDateTime dateFrom = parseDate(searchDTO.getDateFrom());
        LocalDateTime dateTo = parseDate(searchDTO.getDateTo());

        Doubt.DoubtStatus status = null;
        if (searchDTO.getStatus() != null && !searchDTO.getStatus().isEmpty()) {
            status = Doubt.DoubtStatus.valueOf(searchDTO.getStatus().toUpperCase());
        }

        Page<Doubt> doubtPage = doubtRepository.searchDoubts(
                studentId, null, searchDTO.getCourseId(), searchDTO.getSubjectId(),
                status, searchDTO.getSearchTerm(), dateFrom, dateTo, pageable);

        return doubtPage.map(doubt -> toDTO(doubt, false));
    }

    // ═══════════════════════════════════════════════════════════
    // TEACHER: Get Doubts with Filters
    // ═══════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public Page<DoubtDTO> getTeacherDoubts(Long teacherId, DoubtSearchDTO searchDTO) {
        Pageable pageable = PageRequest.of(
                searchDTO.getPage() != null ? searchDTO.getPage() : 0,
                searchDTO.getSize() != null ? searchDTO.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        LocalDateTime dateFrom = parseDate(searchDTO.getDateFrom());
        LocalDateTime dateTo = parseDate(searchDTO.getDateTo());

        Doubt.DoubtStatus status = null;
        if (searchDTO.getStatus() != null && !searchDTO.getStatus().isEmpty()) {
            status = Doubt.DoubtStatus.valueOf(searchDTO.getStatus().toUpperCase());
        }

        Page<Doubt> doubtPage = doubtRepository.searchDoubts(
                null, teacherId, searchDTO.getCourseId(), searchDTO.getSubjectId(),
                status, searchDTO.getSearchTerm(), dateFrom, dateTo, pageable);

        return doubtPage.map(doubt -> toDTO(doubt, false));
    }

    // ═══════════════════════════════════════════════════════════
    // LIVE SEARCH (Dynamic without Enter key)
    // ═══════════════════════════════════════════════════════════

    // In DoubtService.java, update the liveSearch method:

    @Transactional(readOnly = true)
    public List<DoubtSearchSuggestionDTO> liveSearch(Long userId, String role, String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return List.of();
        }

        List<Object[]> results;
        if ("TEACHER".equals(role)) {
            TeacherDTO teacher = teacherService.getTeacherByUserId(userId);
            // Add Pageable.ofSize(10) for the fourth parameter
            results = doubtRepository.searchByTitle(null, teacher.getId(), searchTerm, Pageable.ofSize(10));
        } else {
            StudentDTO student = studentService.getStudentByUserId(userId);
            // Add Pageable.ofSize(10) for the fourth parameter
            results = doubtRepository.searchByTitle(student.getId(), null, searchTerm, Pageable.ofSize(10));
        }

        return results.stream()
                .map(row -> DoubtSearchSuggestionDTO.builder()
                        .doubtId(((Number) row[0]).longValue())
                        .title((String) row[1])
                        .createdAt(row[2] != null ? ((LocalDateTime) row[2]).format(DATE_FORMATTER) : "")
                        .build())
                .limit(5)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════
    // CREATE DOUBT
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO createDoubt(CreateDoubtRequest req) {
        // Get course details
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found: " + req.getCourseId()));

        // Get teacher ID from course
        Long teacherId = null;
        if (course.getTeacher() != null) {
            teacherId = course.getTeacher().getId();
        }

        Doubt doubt = new Doubt();
        doubt.setStudentId(req.getStudentId());
        doubt.setTeacherId(teacherId); // Assign to course teacher
        doubt.setCourseId(req.getCourseId());
        doubt.setSubjectId(req.getSubjectId());
        doubt.setChapterId(req.getChapterId());
        doubt.setTopicId(req.getTopicId());
        doubt.setTitle(req.getTitle());
        doubt.setQuestionText(req.getQuestionText());

        Doubt saved = doubtRepository.save(doubt);
        log.info("Doubt created: id={} student={} teacher={}", saved.getId(), saved.getStudentId(), teacherId);

        return toDTO(saved, false);
    }

    // ═══════════════════════════════════════════════════════════
    // ADD ATTACHMENT (Store as Base64)
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public AttachmentDTO addAttachmentToDoubt(Long doubtId, MultipartFile file) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        try {
            byte[] fileBytes = file.getBytes();
            String base64Data = Base64.getEncoder().encodeToString(fileBytes);

            DoubtAttachment attachment = new DoubtAttachment();
            attachment.setDoubt(doubt);
            attachment.setResponse(null);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileData(fileBytes);
            attachment.setFileType(file.getContentType());
            attachment.setFileSizeKb(file.getSize() / 1024);
            attachment.setBase64Data(base64Data);
            attachment.setUploadedByStudent(true);

            DoubtAttachment saved = attachmentRepository.save(attachment);

            return AttachmentDTO.builder()
                    .id(saved.getId())
                    .doubtId(saved.getDoubt().getId())
                    .fileName(saved.getFileName())
                    .fileType(saved.getFileType())
                    .fileSizeKb(saved.getFileSizeKb())
                    .base64Data(saved.getBase64Data())
                    .createdAt(saved.getCreatedAt())
                    .build();

        } catch (Exception e) {
            log.error("Failed to store attachment", e);
            throw new RuntimeException("Could not store file: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════
    // GET SINGLE DOUBT (with responses and attachments)
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO getDoubtById(Long doubtId, String role, Long userId) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        // Mark teacher responses as read for student
        if ("STUDENT".equals(role)) {
            int marked = responseRepository.markTeacherResponsesAsRead(doubtId);
            if (marked > 0) {
                log.debug("Marked {} teacher responses as read for doubt {}", marked, doubtId);
            }
        }

        return toDTO(doubt, true);
    }

    // ═══════════════════════════════════════════════════════════
    // RESOLVE DOUBT (with 7-day auto-delete)
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public DoubtDTO resolveDoubt(Long doubtId) {
        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found: " + doubtId));

        doubt.setResolved(true);
        doubt.setResolvedAt(LocalDateTime.now());
        doubt.setStatus(Doubt.DoubtStatus.RESOLVED);

        Doubt saved = doubtRepository.save(doubt);
        log.info("Doubt resolved: id={} will be deleted after 7 days", saved.getId());

        return toDTO(saved, false);
    }

    // ═══════════════════════════════════════════════════════════
    // AUTO-DELETE SCHEDULER (Run daily at 2 AM)
    // ═══════════════════════════════════════════════════════════

    @Transactional
    public int deleteOldResolvedDoubts() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        int deletedCount = doubtRepository.deleteResolvedBefore(cutoff);
        if (deletedCount > 0) {
            log.info("Auto-deleted {} resolved doubts older than 7 days", deletedCount);
        }
        return deletedCount;
    }

    // ═══════════════════════════════════════════════════════════
    // HELPER METHODS
    // ═══════════════════════════════════════════════════════════

    private LocalDateTime parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateStr + "T00:00:00");
        } catch (Exception e) {
            return null;
        }
    }

    private DoubtDTO toDTO(Doubt doubt, boolean includeResponses) {
        // Get student details
        StudentDTO student = null;
        try {
            student = studentService.getStudentById(doubt.getStudentId());
        } catch (Exception e) {
            log.warn("Student not found: {}", doubt.getStudentId());
        }

        // Get teacher details
        TeacherDTO teacher = null;
        if (doubt.getTeacherId() != null) {
            try {
                teacher = teacherService.getTeacherById(doubt.getTeacherId());
            } catch (Exception e) {
                log.warn("Teacher not found: {}", doubt.getTeacherId());
            }
        }

        // Get subject details
        Subject subject = subjectRepository.findById(doubt.getSubjectId()).orElse(null);

        // Get course details
        Course course = null;
        if (doubt.getCourseId() != null) {
            course = courseRepository.findById(doubt.getCourseId()).orElse(null);
        }

        // Get attachments
        List<AttachmentDTO> attachments = attachmentRepository
                .findByDoubtIdAndResponseIsNull(doubt.getId())
                .stream()
                .map(this::toAttachmentDTO)
                .collect(Collectors.toList());

        // Get responses if requested
        List<DoubtResponseDTO> responseDTOs = null;
        if (includeResponses) {
            List<DoubtResponse> responses = responseRepository.findByDoubtIdWithAttachments(doubt.getId());
            responseDTOs = responses.stream().map(this::toResponseDTO).collect(Collectors.toList());
        }

        return DoubtDTO.builder()
                .id(doubt.getId())
                .studentId(doubt.getStudentId())
                .studentName(student != null ? student.getFullName() : "")
                .studentImageUrl(student != null ? student.getProfileImageUrl() : "")
                .teacherId(doubt.getTeacherId())
                .teacherName(teacher != null ? teacher.getFullName() : "")
                .subjectId(doubt.getSubjectId())
                .subjectName(subject != null ? subject.getName() : "")
                .courseId(doubt.getCourseId())
                .courseTitle(course != null ? course.getTitle() : "")
                .chapterId(doubt.getChapterId())
                .topicId(doubt.getTopicId())
                .title(doubt.getTitle())
                .questionText(doubt.getQuestionText())
                .status(doubt.getStatus())
                .resolved(doubt.getResolved())
                .resolvedAt(doubt.getResolvedAt())
                .attachments(attachments)
                .responses(responseDTOs)
                .createdAt(doubt.getCreatedAt())
                .updatedAt(doubt.getUpdatedAt())
                .formattedCreatedDate(doubt.getCreatedAt() != null ?
                        doubt.getCreatedAt().format(DATE_FORMATTER) : "")
                .build();
    }

    private DoubtResponseDTO toResponseDTO(DoubtResponse response) {
        String responderName = "";
        String responderImage = "";

        if (response.getResponderRole() == DoubtResponse.ResponderRole.STUDENT) {
            try {
                StudentDTO student = studentService.getStudentById(response.getResponderId());
                responderName = student.getFullName();
                responderImage = student.getProfileImageUrl();
            } catch (Exception ignored) {}
        } else {
            try {
                TeacherDTO teacher = teacherService.getTeacherById(response.getResponderId());
                responderName = teacher.getFullName();
                responderImage = teacher.getProfileImageUrl();
            } catch (Exception ignored) {}
        }

        List<AttachmentDTO> attachments = attachmentRepository
                .findByResponseId(response.getId())
                .stream()
                .map(this::toAttachmentDTO)
                .collect(Collectors.toList());

        return DoubtResponseDTO.builder()
                .id(response.getId())
                .doubtId(response.getDoubt().getId())
                .responderId(response.getResponderId())
                .responderRole(response.getResponderRole())
                .responderName(responderName)
                .responderImageUrl(responderImage)
                .responseText(response.getResponseText())
                .relatedVideoId(response.getRelatedVideoId())
                .relatedTopicId(response.getRelatedTopicId())
                .isHelpful(response.getIsHelpful())
                .isRead(response.getIsRead())
                .attachments(attachments)
                .createdAt(response.getCreatedAt())
                .updatedAt(response.getUpdatedAt())
                .build();
    }

    private AttachmentDTO toAttachmentDTO(DoubtAttachment attachment) {
        return AttachmentDTO.builder()
                .id(attachment.getId())
                .doubtId(attachment.getDoubt() != null ? attachment.getDoubt().getId() : null)
                .responseId(attachment.getResponse() != null ? attachment.getResponse().getId() : null)
                .fileName(attachment.getFileName())
                .fileType(attachment.getFileType())
                .fileSizeKb(attachment.getFileSizeKb())
                .base64Data(attachment.getBase64Data())
                .createdAt(attachment.getCreatedAt())
                .build();
    }
}