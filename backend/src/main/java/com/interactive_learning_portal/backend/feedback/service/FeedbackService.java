package com.interactive_learning_portal.backend.feedback.service;

import com.interactive_learning_portal.backend.authnotes.repository.ParentStudentMappingRepository;
import com.interactive_learning_portal.backend.doubtbot.service.FileStorageService;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.*;
import com.interactive_learning_portal.backend.feedback.entity.Feedback;
import com.interactive_learning_portal.backend.feedback.entity.FeedbackAttachment;
import com.interactive_learning_portal.backend.feedback.enums.*;
import com.interactive_learning_portal.backend.feedback.repository.FeedbackAttachmentRepository;
import com.interactive_learning_portal.backend.feedback.repository.FeedbackRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepo;
    private final FeedbackAttachmentRepository attachmentRepo;
    private final ParentStudentMappingRepository parentStudentMappingRepo;
    private final FileStorageService fileStorageService;

    public FeedbackService(
            FeedbackRepository feedbackRepo,
            FeedbackAttachmentRepository attachmentRepo,
            ParentStudentMappingRepository parentStudentMappingRepo,
            FileStorageService fileStorageService) {
        this.feedbackRepo = feedbackRepo;
        this.attachmentRepo = attachmentRepo;
        this.parentStudentMappingRepo = parentStudentMappingRepo;
        this.fileStorageService = fileStorageService;
    }

    // Student: Test Feedback
    @Transactional
    public FeedbackSubmitResponse submitTestFeedback(
            Long userId, Long testId, FeedbackRequest.TestFeedbackRequest request) {
        Long studentId = requireStudentId(userId);

        String testTitle = feedbackRepo.findTestTitleById(testId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Test not found"));

        if (feedbackRepo.existsByStudentIdAndFeedbackTypeAndReferenceId(
                studentId, FeedbackType.TEST, testId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You have already submitted feedback for this test");
        }

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.TEST);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setStudentId(studentId);
        feedback.setReferenceId(testId);
        feedback.setReferenceName(testTitle);
        feedback.setRating(request.getRating());
        feedback.setDescription(request.getDescription());

        return toSubmitResponse(feedbackRepo.save(feedback));
    }

    // Student: Course Feedback
    @Transactional
    public FeedbackSubmitResponse submitCourseFeedback(
            Long userId, Long courseId, FeedbackRequest.CourseFeedbackRequest request) {
        Long studentId = requireStudentId(userId);

        String courseTitle = feedbackRepo.findCourseTitleById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found"));

        if (feedbackRepo.existsByStudentIdAndFeedbackTypeAndReferenceId(
                studentId, FeedbackType.COURSE, courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You have already submitted feedback for this course");
        }

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.COURSE);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setStudentId(studentId);
        feedback.setReferenceId(courseId);
        feedback.setReferenceName(courseTitle);
        feedback.setRating(request.getRating());
        feedback.setDescription(request.getDescription());

        return toSubmitResponse(feedbackRepo.save(feedback));
    }

    // Student: Application Feedback (with category)
    @Transactional
    public FeedbackSubmitResponse submitStudentAppFeedback(
            Long userId,
            FeedbackRequest.StudentAppFeedbackRequest request,
            List<MultipartFile> files) {
        Long studentId = requireStudentId(userId);

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.STUDENT_APP);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setStudentId(studentId);
        feedback.setTitle(request.getTitle());
        feedback.setDescription(request.getDescription());
        feedback.setCategory(request.getCategory());
        feedback.setSeverity(request.getSeverity() != null ?
                request.getSeverity() : FeedbackSeverity.LOW);

        Feedback saved = feedbackRepo.save(feedback);
        if (files != null && !files.isEmpty()) {
            saveAttachments(saved, files);
        }
        return toSubmitResponse(saved);
    }

    // Parent: Generic Feedback
    @Transactional
    public FeedbackSubmitResponse submitParentAppFeedback(
            Long userId,
            FeedbackRequest.ParentAppFeedbackRequest request,
            List<MultipartFile> files) {
        Long parentId = requireParentId(userId);

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.PARENT_APP);
        feedback.setFeedbackSource(FeedbackSource.PARENT);
        feedback.setParentId(parentId);
        feedback.setTitle(request.getTitle());
        feedback.setDescription(request.getDescription());
        feedback.setSuggestions(request.getSuggestions());

        Feedback saved = feedbackRepo.save(feedback);
        if (files != null && !files.isEmpty()) {
            saveAttachments(saved, files);
        }
        return toSubmitResponse(saved);
    }

    // Student History
    @Transactional(readOnly = true)
    public List<FeedbackHistoryResponse> getStudentFeedbackHistory(Long userId) {
        Long studentId = requireStudentId(userId);
        return feedbackRepo.findByStudentIdOrderByCreatedAtDesc(studentId)
                .stream().map(this::toHistoryResponse).collect(Collectors.toList());
    }

    // Parent History
    @Transactional(readOnly = true)
    public List<FeedbackHistoryResponse> getParentFeedbackHistory(Long userId) {
        Long parentId = requireParentId(userId);
        return feedbackRepo.findByParentIdOrderByCreatedAtDesc(parentId)
                .stream().map(this::toHistoryResponse).collect(Collectors.toList());
    }

    // Admin: Get all with filters
    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getAdminFeedbacks(
            FeedbackType type, FeedbackCategory category,
            FeedbackStatus status, FeedbackSeverity severity) {
        return feedbackRepo.findByFilters(type, category, status, severity)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    // Admin: Get by ID
    @Transactional(readOnly = true)
    public AdminFeedbackResponse getAdminFeedbackById(Long id) {
        return toAdminResponse(feedbackRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found")));
    }

    // Admin: Update status
    @Transactional
    public AdminFeedbackResponse updateFeedbackStatus(
            Long id, FeedbackRequest.UpdateStatusRequest request) {
        Feedback feedback = feedbackRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found"));
        feedback.setStatus(request.getStatus());
        return toAdminResponse(feedbackRepo.save(feedback));
    }

    // Admin: Distinct courses with feedback
    @Transactional(readOnly = true)
    public List<ReferenceNameDto> getDistinctCourseReferences() {
        return feedbackRepo.findDistinctCourseReferences(FeedbackType.COURSE);
    }

    // Admin: Distinct tests with feedback
    @Transactional(readOnly = true)
    public List<ReferenceNameDto> getDistinctTestReferences() {
        return feedbackRepo.findDistinctTestReferences(FeedbackType.TEST);
    }

    // Admin: Filter by specific course
    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getFeedbackByCourseReference(
            Long courseId, FeedbackCategory category) {
        return feedbackRepo.findByReferenceAndType(courseId, FeedbackType.COURSE, category)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    // Admin: Filter by specific test
    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getFeedbackByTestReference(Long testId) {
        return feedbackRepo.findByTestReference(testId, FeedbackType.TEST)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    // Helper methods
    private Long requireStudentId(Long userId) {
        return feedbackRepo.findStudentIdByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only students can perform this action"));
    }

    private Long requireParentId(Long userId) {
        return feedbackRepo.findParentIdByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only parents can perform this action"));
    }

    private void saveAttachments(Feedback feedback, List<MultipartFile> files) {
        List<FeedbackAttachment> attachments = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;
            FeedbackAttachment a = new FeedbackAttachment();
            a.setFeedback(feedback);
            a.setFileUrl(fileStorageService.storeFile(file));
            a.setFileName(file.getOriginalFilename());
            a.setFileType(file.getContentType());
            attachments.add(a);
        }
        attachmentRepo.saveAll(attachments);
        feedback.getAttachments().addAll(attachments);
    }

    private FeedbackSubmitResponse toSubmitResponse(Feedback f) {
        FeedbackSubmitResponse res = new FeedbackSubmitResponse();
        res.setId(f.getId());
        res.setFeedbackType(f.getFeedbackType());
        res.setStatus(f.getStatus());
        res.setReferenceName(f.getReferenceName());
        res.setCreatedAt(f.getCreatedAt());
        return res;
    }

    private FeedbackHistoryResponse toHistoryResponse(Feedback f) {
        FeedbackHistoryResponse res = new FeedbackHistoryResponse();
        res.setId(f.getId());
        res.setFeedbackType(f.getFeedbackType());
        res.setCategory(f.getCategory());
        res.setStatus(f.getStatus());
        res.setReferenceName(f.getReferenceName());
        res.setTitle(f.getTitle());
        res.setRating(f.getRating());
        res.setCreatedAt(f.getCreatedAt());
        return res;
    }

    private AdminFeedbackResponse toAdminResponse(Feedback f) {
        AdminFeedbackResponse res = new AdminFeedbackResponse();
        res.setId(f.getId());
        res.setFeedbackType(f.getFeedbackType());
        res.setFeedbackSource(f.getFeedbackSource());
        res.setStatus(f.getStatus());
        res.setSeverity(f.getSeverity());
        res.setCategory(f.getCategory());
        res.setStudentId(f.getStudentId());
        res.setParentId(f.getParentId());
        res.setReferenceId(f.getReferenceId());
        res.setReferenceName(f.getReferenceName());
        res.setTitle(f.getTitle());
        res.setDescription(f.getDescription());
        res.setSuggestions(f.getSuggestions());
        res.setRating(f.getRating());
        res.setCreatedAt(f.getCreatedAt());
        res.setUpdatedAt(f.getUpdatedAt());
        res.setAttachments(f.getAttachments().stream()
                .map(a -> {
                    AttachmentDto dto = new AttachmentDto();
                    dto.setId(a.getId());
                    dto.setFileUrl(a.getFileUrl());
                    dto.setFileName(a.getFileName());
                    dto.setFileType(a.getFileType());
                    return dto;
                })
                .collect(Collectors.toList()));
        return res;
    }
}