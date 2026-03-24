// Author name: Roshini Emireddy
// This service handles all feedback operations in the application
// It allows users (students, parents, etc.) to submit feedback with optional attachments
// It also lets admins view, filter, and update feedback for management and analytics
package com.interactive_learning_portal.backend.feedback.service;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.AdminRepository;
import com.interactive_learning_portal.backend.authnotes.repository.ParentRepository;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.doubtbot.service.FileStorageService;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackRequest;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse;
import com.interactive_learning_portal.backend.authnotes.entity.ParentStudentMapping;
import com.interactive_learning_portal.backend.authnotes.repository.ParentStudentMappingRepository;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.AdminFeedbackResponse;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.AttachmentDto;
import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.FeedbackSubmitResponse;
import com.interactive_learning_portal.backend.feedback.entity.Feedback;
import com.interactive_learning_portal.backend.feedback.entity.FeedbackAttachment;
import com.interactive_learning_portal.backend.feedback.enums.*;
import com.interactive_learning_portal.backend.feedback.repository.FeedbackAttachmentRepository;
import com.interactive_learning_portal.backend.feedback.repository.FeedbackRepository;
import com.interactive_learning_portal.backend.payment.repository.StudentPurchaseRepository;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.repository.TestRepository;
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

    private final FeedbackRepository           feedbackRepo;
    private final FeedbackAttachmentRepository attachmentRepo;
    private final StudentRepository            studentRepo;
    private final ParentRepository             parentRepo;
    private final AdminRepository              adminRepo;
    private final ParentStudentMappingRepository mappingRepo;
    private final TestRepository               testRepo;
    private final CourseRepository             courseRepo;
    private final StudentPurchaseRepository    purchaseRepo;
    private final FileStorageService           fileStorageService;

    public FeedbackService(
            FeedbackRepository feedbackRepo,
            FeedbackAttachmentRepository attachmentRepo,
            StudentRepository studentRepo,
            ParentRepository parentRepo,
            AdminRepository adminRepo,
            TestRepository testRepo,
            CourseRepository courseRepo,
            StudentPurchaseRepository purchaseRepo,
            FileStorageService fileStorageService,
            ParentStudentMappingRepository mappingRepo
    ) {
        this.feedbackRepo       = feedbackRepo;
        this.attachmentRepo     = attachmentRepo;
        this.studentRepo        = studentRepo;
        this.parentRepo         = parentRepo;
        this.adminRepo          = adminRepo;
        this.testRepo           = testRepo;
        this.courseRepo         = courseRepo;
        this.purchaseRepo       = purchaseRepo;
        this.fileStorageService = fileStorageService;
        this.mappingRepo        = mappingRepo;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1.  TEST FEEDBACK
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Called right after the student submits a test.
     * Access control for the test itself is already handled by the test module —
     * no purchase check needed here.
     *
     * @param userId  users.id from JWT sub
     * @param testId  the test that was just submitted
     * @param request rating + optional description
     */
    @Transactional
    public FeedbackSubmitResponse submitTestFeedback(
            Long userId,
            Long testId,
            FeedbackRequest.TestFeedbackRequest request
    ) {
        // Resolve student from user
        Student student = studentRepo.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only students can submit test feedback"));

        // Resolve test for its title (stored in reference_name)
        Test test = testRepo.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Test not found: " + testId));

        // Guard: one feedback per test per student
        if (feedbackRepo.existsByStudentIdAndFeedbackTypeAndReferenceId(
                student.getId(), FeedbackType.TEST, testId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You have already submitted feedback for this test");
        }

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.TEST);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setUserId(userId);
        feedback.setStudentId(student.getId());
        feedback.setReferenceId(testId);
        feedback.setReferenceName(test.getTitle());          // stored for admin analytics
        feedback.setRating(request.getRating());
        feedback.setDescription(request.getDescription());

        Feedback saved = feedbackRepo.save(feedback);
        return toSubmitResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2.  COURSE FEEDBACK
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Student clicks "Give Feedback" from My Courses → course overview.
     * The course is already in My Courses only because it was purchased —
     * no additional access check needed.
     *
     * @param userId   users.id from JWT sub
     * @param courseId the course being reviewed
     * @param request  rating + optional description
     */
    @Transactional
    public FeedbackSubmitResponse submitCourseFeedback(
            Long userId,
            Long courseId,
            FeedbackRequest.CourseFeedbackRequest request
    ) {
        Student student = studentRepo.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only students can submit course feedback"));

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found: " + courseId));

        // Guard: one feedback per course per student
        if (feedbackRepo.existsByStudentIdAndFeedbackTypeAndReferenceId(
                student.getId(), FeedbackType.COURSE, courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "You have already submitted feedback for this course");
        }

        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.COURSE);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);
        feedback.setUserId(userId);
        feedback.setStudentId(student.getId());
        feedback.setReferenceId(courseId);
        feedback.setReferenceName(course.getTitle());        // stored for admin analytics
        feedback.setRating(request.getRating());
        feedback.setDescription(request.getDescription());

        Feedback saved = feedbackRepo.save(feedback);
        return toSubmitResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3.  APPLICATION FEEDBACK  (any authenticated user via sidebar)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Any logged-in user (student, teacher, parent) can submit application feedback.
     * Attachments are uploaded first as multipart files; their stored URLs are saved
     * as FeedbackAttachment rows.
     *
     * @param userId      users.id from JWT sub
     * @param request     category, title, description, severity
     * @param files       optional list of attachment files
     */
    @Transactional
    public FeedbackSubmitResponse submitApplicationFeedback(
            Long userId,
            FeedbackRequest.ApplicationFeedbackRequest request,
            List<MultipartFile> files
    ) {
        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.APPLICATION);
        feedback.setFeedbackSource(FeedbackSource.STUDENT);  // treated as generic user; source=STUDENT
        feedback.setUserId(userId);
        feedback.setCategory(request.getCategory());
        feedback.setTitle(request.getTitle());
        feedback.setDescription(request.getDescription());
        feedback.setSeverity(request.getSeverity() != null ? request.getSeverity() : FeedbackSeverity.LOW);

        // Try to resolve student_id if the user is a student (best-effort, not required)
        studentRepo.findByUserId(userId).ifPresent(s -> feedback.setStudentId(s.getId()));

        Feedback saved = feedbackRepo.save(feedback);

        // Persist attachments
        if (files != null && !files.isEmpty()) {
            saveAttachments(saved, files);
        }

        return toSubmitResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4.  PARENT FEEDBACK  (parent → sidebar → Feedback)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Parent submits feedback.
     * Rule: the parent's linked student must have at least one active course purchase.
     *

     */
    @Transactional
    public FeedbackSubmitResponse submitParentFeedback(
            Long userId,
            FeedbackRequest.ParentFeedbackRequest request,
            List<MultipartFile> files
    ) {
        // 1. Resolve parent
        var parent = parentRepo.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only parents can submit parent feedback"));

        Long parentId = parent.getId();

        // 2. Get mappings
        List<ParentStudentMapping> mappings =
                mappingRepo.findByParentId(parentId);

        if (mappings.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Your child has not been enrolled yet. Please contact the admin.");
        }

        // 3. Resolve studentId (FIXED: no lambda variable issue)
        Long requestStudentId = request.getStudentId();
        Long finalStudentId;

        if (requestStudentId == null) {
            if (mappings.size() == 1) {
                finalStudentId = mappings.get(0).getStudentId();
            } else {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Multiple students found. Please provide studentId.");
            }
        } else {
            boolean isLinked = mappingRepo
                    .existsByParentIdAndStudentId(parentId, requestStudentId);

            if (!isLinked) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "The student ID provided is not linked to your account");
            }

            finalStudentId = requestStudentId;
        }

        // 4. Fetch student
        Student targetStudent = studentRepo.findById(finalStudentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found: " + finalStudentId));

        // 5. Check active purchase
        boolean hasActivePurchase = hasAnyActivePurchase(targetStudent.getId());
        if (!hasActivePurchase) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Your child has not enrolled in any course yet.");
        }

        // 6. Save feedback
        Feedback feedback = new Feedback();
        feedback.setFeedbackType(FeedbackType.PARENT);
        feedback.setFeedbackSource(FeedbackSource.PARENT);
        feedback.setUserId(userId);
        feedback.setParentId(parentId);
        feedback.setStudentId(finalStudentId);
        feedback.setCategory(request.getCategory());
        feedback.setTitle(request.getTitle());
        feedback.setDescription(request.getDescription());
        feedback.setSeverity(
                request.getSeverity() != null ? request.getSeverity() : FeedbackSeverity.LOW
        );

        Feedback saved = feedbackRepo.save(feedback);

        // 7. Attachments
        if (files != null && !files.isEmpty()) {
            saveAttachments(saved, files);
        }

        return toSubmitResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 5.  ADMIN — list with filters
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getAdminFeedbacks(
            FeedbackType type,
            FeedbackSource source,
            FeedbackStatus status,
            FeedbackSeverity severity
    ) {
        return feedbackRepo.findByFilters(type, source, status, severity)
                .stream()
                .map(this::toAdminResponse)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 6.  ADMIN — get single feedback detail
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AdminFeedbackResponse getAdminFeedbackById(Long feedbackId) {
        Feedback feedback = feedbackRepo.findById(feedbackId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found: " + feedbackId));
        return toAdminResponse(feedback);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 7.  ADMIN — update status
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public AdminFeedbackResponse updateFeedbackStatus(
            Long feedbackId,
            FeedbackRequest.UpdateStatusRequest request
    ) {
        Feedback feedback = feedbackRepo.findById(feedbackId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found: " + feedbackId));

        feedback.setStatus(request.getStatus());
        Feedback saved = feedbackRepo.save(feedback);
        return toAdminResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 8.  ADMIN — analytics: feedback for a specific test
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getFeedbackByTest(Long testId) {
        return feedbackRepo.findByTestId(testId)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 9.  ADMIN — analytics: feedback for a specific course
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AdminFeedbackResponse> getFeedbackByCourse(Long courseId) {
        return feedbackRepo.findByCourseId(courseId)
                .stream().map(this::toAdminResponse).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Checks whether a student has at least one active purchase
     * across both direct and bundle purchase paths.
     */
    private boolean hasAnyActivePurchase(Long studentId) {
        List<Long> direct = purchaseRepo.findDirectSubjectIdsByStudentId(studentId);
        if (!direct.isEmpty()) return true;
        List<Long> bundle = purchaseRepo.findBundleSubjectIdsByStudentId(studentId);
        return !bundle.isEmpty();
    }

    /**
     * Stores uploaded files via FileStorageService and links them to the feedback.
     */
    private void saveAttachments(Feedback feedback, List<MultipartFile> files) {
        List<FeedbackAttachment> attachments = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;

            String url = fileStorageService.storeFile(file);

            FeedbackAttachment attachment = new FeedbackAttachment();
            attachment.setFeedback(feedback);
            attachment.setFileUrl(url);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileType(file.getContentType());
            attachments.add(attachment);
        }
        attachmentRepo.saveAll(attachments);
        feedback.getAttachments().addAll(attachments);
    }

    /** Maps Feedback → slim submit response */
    private FeedbackSubmitResponse toSubmitResponse(Feedback f) {
        FeedbackSubmitResponse res = new FeedbackSubmitResponse();
        res.setId(f.getId());
        res.setFeedbackType(f.getFeedbackType());
        res.setStatus(f.getStatus());
        res.setReferenceName(f.getReferenceName());
        res.setCreatedAt(f.getCreatedAt());
        return res;
    }

    /** Maps Feedback → full admin response */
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

        List<AttachmentDto> attachmentDtos = f.getAttachments().stream()
                .map(a -> new AttachmentDto(a.getId(), a.getFileUrl(), a.getFileName(), a.getFileType()))
                .collect(Collectors.toList());
        res.setAttachments(attachmentDtos);

        return res;
    }
}