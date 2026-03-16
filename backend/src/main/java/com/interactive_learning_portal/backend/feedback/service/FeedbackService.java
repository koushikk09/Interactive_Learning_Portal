package com.interactive_learning_portal.backend.feedback.service;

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
    // ═══════════════════════════════════════════════════════════════

    public FeedbackResponse submitFeedback(Long userId, String role,
                                           FeedbackRequest request,
                                           List<MultipartFile> files) {

        validateRequest(request);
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

        feedback.setReviewedByAdminId(adminUserId);
        feedback.setReviewedAt(LocalDateTime.now());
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

        // 🔴 ROLE ID MAPPING
        mapRoleIds(f, userId, role);

        f.setFeedbackType(req.getFeedbackType());
        f.setDescription(req.getDescription());
        f.setRating(req.getRating());
        f.setCourseId(req.getCourseId());
        f.setTestAttemptId(req.getTestAttemptId());
        f.setTestId(req.getTestId());
        f.setStudentId(req.getStudentId());
        f.setParentCategory(req.getParentCategory());
        f.setTitle(req.getTitle());
        f.setAppCategory(req.getAppCategory());
        f.setSeverity(req.getSeverity());

        return f;
    }

    private void mapRoleIds(Feedback feedback, Long userId, String role) {

        switch (role) {

            case "STUDENT" -> {

                Long studentId = studentRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException("Student not found"))
                        .getId();

                feedback.setStudentId(studentId);
            }

            case "PARENT" -> {

                Long parentId = parentRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException("Parent not found"))
                        .getId();

                feedback.setParentId(parentId);
            }

            case "TEACHER" -> {

                teacherRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException("Teacher not found"));
            }

            case "ADMIN" -> {

                adminRepository
                        .findById(userId)
                        .orElseThrow(() -> new IllegalStateException("Admin not found"));
            }
        }
    }
    private void validateRequest(FeedbackRequest req) {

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

            String storedName = fileStorageService.storeFile(file);

            FeedbackAttachment attachment = new FeedbackAttachment();

            attachment.setFeedback(feedback);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileUrl(storedName);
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