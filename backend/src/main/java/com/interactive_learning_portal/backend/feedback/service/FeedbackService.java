package com.interactive_learning_portal.backend.feedback.service;

import com.interactive_learning_portal.backend.authnotes.repository.ParentStudentMappingRepository;
import com.interactive_learning_portal.backend.doubtbot.service.FileStorageService;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.AdminFeedbackResponse;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.AttachmentDto;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.FeedbackSubmitResponse;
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

/**
 * FeedbackService — optimized to the minimum set of DB queries per operation.
 *
 * Query counts per endpoint (after optimization):
 *
 *   TEST FEEDBACK      → 3 queries: studentId lookup, testTitle lookup, duplicate check + insert
 *   COURSE FEEDBACK    → 3 queries: studentId lookup, courseTitle lookup, duplicate check + insert
 *   APPLICATION FEEDBACK → 2 queries: studentId lookup (best-effort), insert
 *   PARENT FEEDBACK    → 4 queries: parentId lookup, student-link check, purchase check, insert
 *
 * The 2 user+user_roles queries that appear in every request are fired by the
 * JwtAuthenticationFilter (loadUserByUserId + userRepo.findById) before this
 * service is ever called — they cannot be eliminated from here.
 *
 * Removed dependencies vs previous version:
 *   - StudentRepository  (replaced by scalar native query on FeedbackRepository)
 *   - ParentRepository   (replaced by scalar native query on FeedbackRepository)
 *   - AdminRepository    (was unused)
 *   - TestRepository     (replaced by scalar title-only native query)
 *   - CourseRepository   (replaced by scalar title-only native query — eliminates the
 *                         massive Course join across exam/subject/teacher/user_roles)
 *   - StudentPurchaseRepository (replaced by single countActivePurchases query)
 */
@Service
public class FeedbackService {

    private final FeedbackRepository               feedbackRepo;
    private final FeedbackAttachmentRepository     attachmentRepo;
    private final ParentStudentMappingRepository   parentStudentMappingRepo;
    private final FileStorageService               fileStorageService;

    public FeedbackService(
            FeedbackRepository feedbackRepo,
            FeedbackAttachmentRepository attachmentRepo,
            ParentStudentMappingRepository parentStudentMappingRepo,
            FileStorageService fileStorageService
    ) {
        this.feedbackRepo              = feedbackRepo;
        this.attachmentRepo            = attachmentRepo;
        this.parentStudentMappingRepo  = parentStudentMappingRepo;
        this.fileStorageService        = fileStorageService;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1.  TEST FEEDBACK
    //     Queries: SELECT students.id | SELECT tests.title | EXISTS feedback | INSERT
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public FeedbackSubmitResponse submitTestFeedback(
            Long userId,
            Long testId,
            FeedbackRequest.TestFeedbackRequest request
    ) {
        // Q1 — scalar: only students.id, no User/roles join
        Long studentId = feedbackRepo.findStudentIdByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only students can submit test feedback"));

        // Q2 — scalar: only tests.title, no entity load
        String testTitle = feedbackRepo.findTestTitleById(testId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Test not found: " + testId));

        // Q3 — exists check (duplicate guard)
        if (feedbackRepo.existsByStudentIdAndFeedbackTypeAndReferenceId(studentId, FeedbackType.TEST, testId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You have already submitted feedback for this test");
        }

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.TEST);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setUserId(userId);
        feedback.setStudentId(studentId);
        feedback.setReferenceId(testId);
        feedback.setReferenceName(testTitle);
        feedback.setRating(request.getRating());
        feedback.setDescription(request.getDescription());

        // Q4 — INSERT
        return toSubmitResponse(feedbackRepo.save(feedback));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2.  COURSE FEEDBACK
    //     Queries: SELECT students.id | SELECT courses.title | EXISTS feedback | INSERT
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public FeedbackSubmitResponse submitCourseFeedback(
            Long userId,
            Long courseId,
            FeedbackRequest.CourseFeedbackRequest request
    ) {
        // Q1 — scalar: only students.id
        Long studentId = feedbackRepo.findStudentIdByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only students can submit course feedback"));

        // Q2 — scalar: only courses.title  (no exam/subject/teacher/user_roles join)
        String courseTitle = feedbackRepo.findCourseTitleById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found: " + courseId));

        // Q3 — exists check (duplicate guard)
        if (feedbackRepo.existsByStudentIdAndFeedbackTypeAndReferenceId(studentId, FeedbackType.COURSE, courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You have already submitted feedback for this course");
        }

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.COURSE);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setUserId(userId);
        feedback.setStudentId(studentId);
        feedback.setReferenceId(courseId);
        feedback.setReferenceName(courseTitle);
        feedback.setRating(request.getRating());
        feedback.setDescription(request.getDescription());

        // Q4 — INSERT
        return toSubmitResponse(feedbackRepo.save(feedback));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3.  APPLICATION FEEDBACK  (any authenticated user)
    //     Queries: SELECT students.id (best-effort, may return empty) | INSERT
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public FeedbackSubmitResponse submitApplicationFeedback(
            Long userId,
            FeedbackRequest.ApplicationFeedbackRequest request,
            List<MultipartFile> files
    ) {
        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.APPLICATION);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setUserId(userId);
        feedback.setCategory(request.getCategory());
        feedback.setTitle(request.getTitle());
        feedback.setDescription(request.getDescription());
        feedback.setSeverity(request.getSeverity() != null ? request.getSeverity() : FeedbackSeverity.LOW);

        // Q1 — best-effort: set studentId if the user happens to be a student
        feedbackRepo.findStudentIdByUserId(userId).ifPresent(feedback::setStudentId);

        // Q2 — INSERT
        Feedback saved = feedbackRepo.save(feedback);

        if (files != null && !files.isEmpty()) {
            saveAttachments(saved, files);
        }

        return toSubmitResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4.  PARENT FEEDBACK
    //     Queries: SELECT parents.id | EXISTS parent_student_mapping | COUNT purchases | INSERT
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public FeedbackSubmitResponse submitParentFeedback(
            Long userId,
            FeedbackRequest.ParentFeedbackRequest request,
            List<MultipartFile> files
    ) {
        // ───────────── 1. Parent Validation ─────────────
        Long parentId = feedbackRepo.findParentIdByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only parents can submit feedback"));

        if (!parentStudentMappingRepo.existsByParentIdAndStudentId(parentId, request.getStudentId())) {
            boolean hasAnyChildren = !parentStudentMappingRepo.findByParentId(parentId).isEmpty();
            if (!hasAnyChildren) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Your child has not been enrolled yet.");
            }
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid student mapping");
        }

        if (feedbackRepo.countActivePurchases(request.getStudentId()) == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student is not enrolled in any course");
        }

        // ───────────── 2. CATEGORY BASED VALIDATION ─────────────
        switch (request.getCategory()) {

            case STUDENT_PERFORMANCE:
            case COURSE:
                if (request.getRating() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating is required");
                }
                if (request.getDescription() == null || request.getDescription().isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment is required");
                }
                break;

            case APPLICATION:
                if (request.getTitle() == null || request.getTitle().isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
                }
                if (request.getDescription() == null || request.getDescription().isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description is required");
                }
                if (request.getSeverity() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Severity is required");
                }
                break;

            case OTHER:
                if (request.getTitle() == null || request.getTitle().isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
                }
                if (request.getDescription() == null || request.getDescription().isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description is required");
                }
                break;

            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category");
        }

        // ───────────── 3. SAVE FEEDBACK ─────────────
        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.PARENT);
        feedback.setFeedbackSource(FeedbackSource.PARENT);
        feedback.setUserId(userId);
        feedback.setParentId(parentId);
        feedback.setStudentId(request.getStudentId());
        feedback.setCategory(request.getCategory());

        // Common mapping
        feedback.setTitle(request.getTitle());
        feedback.setDescription(request.getDescription());
        feedback.setRating(request.getRating());

        // Only APPLICATION
        if (request.getCategory() == FeedbackCategory.APPLICATION) {
            feedback.setSeverity(request.getSeverity());
        }

        Feedback saved = feedbackRepo.save(feedback);

        // ───────────── 4. ATTACHMENTS ─────────────
        if (files != null && !files.isEmpty()) {
            saveAttachments(saved, files);
        }

        return toSubmitResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN — list with filters
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getAdminFeedbacks(
            FeedbackType type, FeedbackSource source,
            FeedbackStatus status, FeedbackSeverity severity
    ) {
        return feedbackRepo.findByFilters(type, source, status, severity)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN — single feedback detail
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AdminFeedbackResponse getAdminFeedbackById(Long feedbackId) {
        return toAdminResponse(feedbackRepo.findById(feedbackId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found: " + feedbackId)));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN — update status
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public AdminFeedbackResponse updateFeedbackStatus(Long feedbackId, FeedbackRequest.UpdateStatusRequest request) {
        Feedback feedback = feedbackRepo.findById(feedbackId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found: " + feedbackId));
        feedback.setStatus(request.getStatus());
        return toAdminResponse(feedbackRepo.save(feedback));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN — analytics by test / course
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getFeedbackByTest(Long testId) {
        return feedbackRepo.findByTestId(testId)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getFeedbackByCourse(Long courseId) {
        return feedbackRepo.findByCourseId(courseId)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void saveAttachments(Feedback feedback, List<MultipartFile> files) {
        List<FeedbackAttachment> attachments = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;
            FeedbackAttachment attachment = new FeedbackAttachment();
            attachment.setFeedback(feedback);
            attachment.setFileUrl(fileStorageService.storeFile(file));
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileType(file.getContentType());
            attachments.add(attachment);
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

    private AdminFeedbackResponse toAdminResponse(Feedback f) {
        AdminFeedbackResponse res = new AdminFeedbackResponse();
        res.setId(f.getId());
        res.setFeedbackType(f.getFeedbackType());
        res.setFeedbackSource(f.getFeedbackSource());
        res.setStatus(f.getStatus());
        res.setSeverity(f.getSeverity());
        res.setCategory(f.getCategory());
        res.setUserId(f.getUserId());
        res.setStudentId(f.getStudentId());
        res.setParentId(f.getParentId());
        res.setReferenceId(f.getReferenceId());
        res.setReferenceName(f.getReferenceName());
        res.setTitle(f.getTitle());
        res.setDescription(f.getDescription());
        res.setRating(f.getRating());
        res.setCreatedAt(f.getCreatedAt());
        res.setUpdatedAt(f.getUpdatedAt());
        res.setAttachments(f.getAttachments().stream()
                .map(a -> new AttachmentDto(a.getId(), a.getFileUrl(), a.getFileName(), a.getFileType()))
                .collect(Collectors.toList()));
        return res;
    }
}