package com.interactive_learning_portal.backend.feedback.service;

import com.interactive_learning_portal.backend.authnotes.entity.Admin;
import com.interactive_learning_portal.backend.authnotes.repository.AdminRepository;
import com.interactive_learning_portal.backend.authnotes.repository.ParentRepository;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.doubtbot.service.FileStorageService;
import com.interactive_learning_portal.backend.feedback.dto.*;
import com.interactive_learning_portal.backend.feedback.entity.Feedback;
import com.interactive_learning_portal.backend.feedback.entity.FeedbackAttachment;
import com.interactive_learning_portal.backend.feedback.enums.*;
import com.interactive_learning_portal.backend.feedback.repository.FeedbackAttachmentRepository;
import com.interactive_learning_portal.backend.feedback.repository.FeedbackRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final FeedbackAttachmentRepository attachmentRepository;
    private final FileStorageService fileStorageService;

    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;
    private final TeacherRepository teacherRepository;
    private final AdminRepository adminRepository;

    // ═══════════════════════════════════════════════════════════════
    // SUBMIT
    //
    // userId  – users.id extracted from the JWT token (sub claim)
    // role    – "STUDENT" | "TEACHER" | "PARENT" | "ADMIN"
    //           extracted from the JWT authorities by the controller
    // ═══════════════════════════════════════════════════════════════

    public FeedbackResponse submitFeedback(Long userId, String role,
                                           FeedbackRequest request,
                                           List<MultipartFile> files) {

        validateRequest(request, role);
        checkDuplicates(userId, request);

        Feedback feedback = mapToEntity(request, userId, role);

        Feedback saved = feedbackRepository.save(feedback);

        saveAttachments(saved, files);

        return toResponse(feedbackRepository.findById(saved.getId()).orElseThrow());
    }

    // ═══════════════════════════════════════════════════════════════
    // USER SIDE
    // ═══════════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public List<FeedbackResponse> getMyFeedback(Long userId) {

        return feedbackRepository.findBySubmittedByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getFeedbackById(Long id) {

        return toResponse(findOrThrow(id));
    }

    public FeedbackResponse markAsRead(Long feedbackId, Long userId) {

        Feedback feedback = findOrThrow(feedbackId);

        if (!feedback.getSubmittedByUserId().equals(userId)) {
            throw new IllegalStateException("Access denied: not your feedback.");
        }

        feedback.setIsReadByUser(true);

        return toResponse(feedbackRepository.save(feedback));
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {

        return feedbackRepository.countBySubmittedByUserIdAndIsReadByUser(userId, false);
    }

    // ═══════════════════════════════════════════════════════════════
    // ADMIN SIDE
    // ═══════════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getAllFeedback(Pageable pageable) {

        return feedbackRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> filterFeedback(
            FeedbackType type,
            FeedbackAdminStatus status,
            FeedbackSeverity severity,
            Long userId,
            Pageable pageable) {

        return feedbackRepository
                .findWithFilters(type, status, severity, userId, pageable)
                .map(this::toResponse);
    }

    // ═══════════════════════════════════════════════════════════════
    // ADMIN UPDATE STATUS
    // ═══════════════════════════════════════════════════════════════

    public FeedbackResponse updateFeedbackStatus(Long feedbackId,
                                                 Long adminUserId,
                                                 AdminStatusUpdateRequest request) {

        Feedback feedback = findOrThrow(feedbackId);

        feedback.setAdminStatus(request.getStatus());

        if (request.getAdminNotes() != null) {
            feedback.setAdminNotes(request.getAdminNotes());
        }

        // adminUserId comes from the JWT token — guaranteed to be the acting admin
        feedback.setReviewedByAdminId(adminUserId);
        feedback.setReviewedAt(LocalDateTime.now());
        // flag user so they see the status update as unread
        feedback.setIsReadByUser(false);

        return toResponse(feedbackRepository.save(feedback));
    }

    // ═══════════════════════════════════════════════════════════════
    // ANALYTICS
    // ═══════════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public FeedbackAnalyticsResponse getAnalytics() {

        long total = feedbackRepository.count();

        Map<String, Long> byType = new HashMap<>();
        for (Object[] row : feedbackRepository.countByEachType()) {
            byType.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, Long> byStatus = new HashMap<>();
        for (Object[] row : feedbackRepository.countByEachStatus()) {
            byStatus.put(row[0].toString(), (Long) row[1]);
        }

        return new FeedbackAnalyticsResponse(total, byType, byStatus);
    }

    // ═══════════════════════════════════════════════════════════════
    // PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════════

    private Feedback mapToEntity(FeedbackRequest req, Long userId, String role) {

        Feedback f = new Feedback();

        f.setSubmittedByUserId(userId);
        f.setSubmitterRole(role);

        // Resolve role-specific profile IDs from the users.id in the token
        mapRoleIds(f, userId, role);

        f.setFeedbackType(req.getFeedbackType());
        f.setDescription(req.getDescription());
        f.setRating(req.getRating());
        f.setCourseId(req.getCourseId());
        f.setTestAttemptId(req.getTestAttemptId());
        f.setTestId(req.getTestId());
        f.setParentCategory(req.getParentCategory());
        f.setTitle(req.getTitle());
        f.setAppCategory(req.getAppCategory());
        f.setSeverity(req.getSeverity());

        // For PARENT feedback: the request carries the *child's* studentId
        // (the parent selects which child this feedback is about).
        // This is the only id that legitimately comes from the request.
        if (req.getFeedbackType() == FeedbackType.PARENT && req.getStudentId() != null) {
            f.setStudentId(req.getStudentId());
        }

        return f;
    }

    /**
     * Maps the users.id from the JWT token to the role-specific profile id
     * (students.id / parents.id / teachers.id) and stores it on the Feedback entity.
     *
     * This is the single source of truth — the frontend never sends these ids.
     *
     * FIX 1 (TEACHER): previously found the teacher but never stored the id.
     * FIX 2 (ADMIN):   previously called adminRepository.findById(userId) which
     *                  looked up the Admin by its own PK, not by the linked user id.
     *                  Changed to findByUserId so the mapping is correct.
     */
    private void mapRoleIds(Feedback feedback, Long userId, String role) {

        switch (role) {

            case "STUDENT" -> {
                Long studentId = studentRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Student profile not found for userId: " + userId))
                        .getId();

                feedback.setStudentId(studentId);
            }

            case "PARENT" -> {
                Long parentId = parentRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Parent profile not found for userId: " + userId))
                        .getId();

                feedback.setParentId(parentId);
            }

            case "TEACHER" -> {
                Long teacherId = teacherRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Teacher profile not found for userId: " + userId))
                        .getId();

                // Store teacherId so admin can identify who submitted the feedback
                feedback.setTeacherId(teacherId);
            }

            case "ADMIN" -> {
                // Verify the admin exists; store nothing extra — the userId is enough
                // FIX: must query by userId (user FK), not by admin PK
                adminRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Admin profile not found for userId: " + userId));
            }

            default -> log.warn("Unknown role '{}' for userId {}", role, userId);
        }
    }

    private void validateRequest(FeedbackRequest req, String role) {

        switch (req.getFeedbackType()) {

            case COURSE -> {
                if (req.getCourseId() == null)
                    throw new IllegalArgumentException("courseId is required for COURSE feedback.");

                if (req.getRating() == null)
                    throw new IllegalArgumentException("rating is required for COURSE feedback.");
            }

            case TEST -> {
                if (req.getTestAttemptId() == null)
                    throw new IllegalArgumentException("testAttemptId is required for TEST feedback.");

                if (req.getTestId() == null)
                    throw new IllegalArgumentException("testId is required for TEST feedback.");

                if (req.getRating() == null)
                    throw new IllegalArgumentException("rating is required for TEST feedback.");
            }

            case PARENT -> {
                if (!"PARENT".equalsIgnoreCase(role))
                    throw new IllegalStateException("Only PARENT users can submit PARENT feedback.");

                if (req.getStudentId() == null)
                    throw new IllegalArgumentException("studentId is required for PARENT feedback.");

                if (req.getParentCategory() == null)
                    throw new IllegalArgumentException("category is required for PARENT feedback.");

                if (req.getTitle() == null || req.getTitle().isBlank())
                    throw new IllegalArgumentException("title is required for PARENT feedback.");
            }

            case APPLICATION -> {
                if (req.getAppCategory() == null)
                    throw new IllegalArgumentException("category is required for APPLICATION feedback.");

                if (req.getSeverity() == null)
                    throw new IllegalArgumentException("severity is required for APPLICATION feedback.");
            }
        }
    }

    private void checkDuplicates(Long userId, FeedbackRequest req) {

        if (req.getFeedbackType() == FeedbackType.COURSE) {
            feedbackRepository
                    .findBySubmittedByUserIdAndCourseId(userId, req.getCourseId())
                    .ifPresent(f -> {
                        throw new IllegalStateException(
                                "You have already submitted feedback for this course.");
                    });
        }

        if (req.getFeedbackType() == FeedbackType.TEST) {
            feedbackRepository
                    .findBySubmittedByUserIdAndTestAttemptId(userId, req.getTestAttemptId())
                    .ifPresent(f -> {
                        throw new IllegalStateException(
                                "You have already submitted feedback for this test attempt.");
                    });
        }
    }

    private void saveAttachments(Feedback feedback, List<MultipartFile> files) {

        if (files == null || files.isEmpty()) return;

        for (MultipartFile file : files) {

            if (file == null || file.isEmpty()) continue;

            String storedUrl = fileStorageService.storeFile(file);

            FeedbackAttachment attachment = new FeedbackAttachment();
            attachment.setFeedback(feedback);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileUrl(storedUrl);
            attachment.setFileType(file.getContentType());
            attachment.setFileSizeKb(file.getSize() / 1024);

            attachmentRepository.save(attachment);
        }
    }

    private Feedback findOrThrow(Long id) {

        return feedbackRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback not found with id: " + id));
    }

    private FeedbackResponse toResponse(Feedback f) {

        FeedbackResponse dto = new FeedbackResponse();

        dto.setId(f.getId());
        dto.setFeedbackType(f.getFeedbackType());
        dto.setSubmitterRole(f.getSubmitterRole());
        dto.setSubmittedByUserId(f.getSubmittedByUserId());
        dto.setDescription(f.getDescription());
        dto.setRating(f.getRating());
        dto.setCourseId(f.getCourseId());
        dto.setTestAttemptId(f.getTestAttemptId());
        dto.setTestId(f.getTestId());
        dto.setParentId(f.getParentId());
        dto.setStudentId(f.getStudentId());
        dto.setTeacherId(f.getTeacherId());
        dto.setParentCategory(f.getParentCategory());
        dto.setTitle(f.getTitle());
        dto.setAppCategory(f.getAppCategory());
        dto.setSeverity(f.getSeverity());
        dto.setAdminStatus(f.getAdminStatus());
        dto.setAdminNotes(f.getAdminNotes());
        dto.setReviewedByAdminId(f.getReviewedByAdminId());
        dto.setReviewedAt(f.getReviewedAt());
        dto.setIsReadByUser(f.getIsReadByUser());
        dto.setCreatedAt(f.getCreatedAt());
        dto.setUpdatedAt(f.getUpdatedAt());

        if (f.getAttachments() != null) {
            dto.setAttachments(
                    f.getAttachments()
                            .stream()
                            .map(a -> {
                                AttachmentDTO ad = new AttachmentDTO();
                                ad.setId(a.getId());
                                ad.setFileName(a.getFileName());
                                ad.setFileUrl(a.getFileUrl());
                                ad.setFileType(a.getFileType());
                                ad.setFileSizeKb(a.getFileSizeKb());
                                ad.setUploadedAt(a.getUploadedAt());
                                return ad;
                            }).collect(Collectors.toList()));
        }

        return dto;
    }
}
