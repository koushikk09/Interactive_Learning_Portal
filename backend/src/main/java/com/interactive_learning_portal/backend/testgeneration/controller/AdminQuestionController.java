/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Admin question management endpoints for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.PdfImportResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;
import com.interactive_learning_portal.backend.testgeneration.enums.QuestionType;
import com.interactive_learning_portal.backend.testgeneration.security.AdminAuthGuard;
import com.interactive_learning_portal.backend.testgeneration.service.CatalogService;
import com.interactive_learning_portal.backend.testgeneration.service.PdfQuestionImportService;
import com.interactive_learning_portal.backend.testgeneration.service.QuestionService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/questions")
public class AdminQuestionController {

    private final AdminAuthGuard adminAuthGuard;
    private final QuestionService questionService;
    private final PdfQuestionImportService pdfQuestionImportService;
    private final CatalogService catalogService;

    public AdminQuestionController(AdminAuthGuard adminAuthGuard,
                                   QuestionService questionService,
                                   PdfQuestionImportService pdfQuestionImportService,
                                   CatalogService catalogService) {
        this.adminAuthGuard = adminAuthGuard;
        this.questionService = questionService;
        this.pdfQuestionImportService = pdfQuestionImportService;
        this.catalogService = catalogService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateQuestionResponse> createQuestion(
            HttpServletRequest request,
            @RequestBody CreateQuestionRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        body.setTeacherId(admin.getId());
        Question saved = questionService.saveQuestionFromRequest(body);
        return ResponseEntity.ok(questionService.toCreateQuestionResponse(saved, body));
    }

    @PostMapping(value = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Question>> createQuestions(
            HttpServletRequest request,
            @RequestBody List<CreateQuestionRequest> questions) {
        User admin = adminAuthGuard.requireAdmin(request);
        if (questions != null) {
            for (CreateQuestionRequest question : questions) {
                if (question != null) {
                    question.setTeacherId(admin.getId());
                }
            }
        }
        return ResponseEntity.ok(questionService.saveQuestionsFromRequests(questions));
    }

    @PostMapping(value = "/upload-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PdfImportResponse> uploadQuestionsPdf(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long courseId,
            @RequestParam String subjectName,
            @RequestParam String topicName,
            @RequestParam String chapterName,
            @RequestParam(defaultValue = "MCQ") QuestionType questionType,
            @RequestParam(defaultValue = "MEDIUM") Difficulty difficulty,
            @RequestParam(defaultValue = "1") Integer marks,
            @RequestParam(defaultValue = "false") boolean persist) {
        User admin = adminAuthGuard.requireAdmin(request);
        String extractedText = pdfQuestionImportService.extractText(file);

        CatalogService.CatalogContext catalog = catalogService.resolveCatalogContext(
                null,
                null,
                null,
                subjectName,
                topicName,
                chapterName
        );

        Integer subjectId = Math.toIntExact(catalog.subjectId());
        Integer topicId = Math.toIntExact(catalog.topicId());
        Integer chapterId = Math.toIntExact(catalog.chapterId());

        List<Question> questions = pdfQuestionImportService.parseQuestions(
                extractedText,
                subjectId,
                topicId,
                chapterId,
                questionType,
                difficulty.name(),
                marks,
                admin.getId()
        );

        if (courseId != null) {
            Integer resolvedCourseId = Math.toIntExact(courseId);
            for (Question question : questions) {
                question.setCourseId(resolvedCourseId);
            }
        }

        if (persist) {
            questions = questionService.saveQuestions(questions);
        }

        PdfImportResponse response = new PdfImportResponse();
        response.setExtractedText(extractedText);
        response.setQuestions(questions);
        response.setExtractedCount(questions.size());
        response.setSavedCount(persist ? questions.size() : 0);
        return ResponseEntity.ok(response);
    }
}
