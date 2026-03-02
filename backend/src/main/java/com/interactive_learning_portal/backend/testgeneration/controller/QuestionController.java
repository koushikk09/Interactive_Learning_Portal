package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.interactive_learning_portal.backend.testgeneration.dto.PdfImportResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;
import com.interactive_learning_portal.backend.testgeneration.service.PdfQuestionImportService;
import com.interactive_learning_portal.backend.testgeneration.service.QuestionService;

@RestController
@RequestMapping({"/api/teacher/questions", "/api/questions"})
public class QuestionController {

    private final QuestionService questionService;
    private final PdfQuestionImportService pdfQuestionImportService;

    public QuestionController(QuestionService questionService,
                              PdfQuestionImportService pdfQuestionImportService) {
        this.questionService = questionService;
        this.pdfQuestionImportService = pdfQuestionImportService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Question> createQuestion(
            @Valid @RequestBody Question question) {

        Question saved = questionService.saveQuestion(question);
        return ResponseEntity.ok(saved);
    }

    @PostMapping(value = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Question>> createQuestions(
            @RequestBody List<@Valid Question> questions) {

        List<Question> saved = questionService.saveQuestions(questions);
        return ResponseEntity.ok(saved);
    }

    @PostMapping(value = "/upload-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PdfImportResponse> uploadQuestionsPdf(
            @RequestParam("file") MultipartFile file,
            @RequestParam Integer subjectId,
            @RequestParam Integer topicId,
            @RequestParam Integer chapterId,
            @RequestParam(defaultValue = "MEDIUM") Difficulty difficulty,
            @RequestParam(defaultValue = "1") Integer marks,
            @RequestParam(defaultValue = "false") boolean persist) {

        String extractedText = pdfQuestionImportService.extractText(file);
        List<Question> questions = pdfQuestionImportService.parseQuestions(
                extractedText,
                subjectId,
                topicId,
                chapterId,
                difficulty.name(),
                marks
        );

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

    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long chapterId) {

        if (subjectId != null && topicId != null && chapterId != null) {
            return ResponseEntity.ok(
                    questionService.getQuestionsBySubjectTopicAndChapter(subjectId, topicId, chapterId)
            );
        }

        if (subjectId != null && topicId != null) {
            return ResponseEntity.ok(
                    questionService.getQuestionsBySubjectAndTopic(subjectId, topicId)
            );
        }

        return ResponseEntity.ok(questionService.getAllQuestions());
    }
}
