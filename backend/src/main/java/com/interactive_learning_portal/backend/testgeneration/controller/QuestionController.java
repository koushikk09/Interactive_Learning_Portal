package com.interactive_learning_portal.backend.testgeneration.controller;
 
import java.util.List;
 
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
<<<<<<< HEAD
=======

>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.doubtbot.service.FileStorageService;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.ImageUploadResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.LatexSnippetCategoryDto;
import com.interactive_learning_portal.backend.testgeneration.dto.MathSymbolCategoryDto;
import com.interactive_learning_portal.backend.testgeneration.dto.PdfImportResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionBankCardView;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionBankSummaryResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.TeacherQuestionGroupView;
import com.interactive_learning_portal.backend.testgeneration.dto.TeacherQuestionView;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;
import com.interactive_learning_portal.backend.testgeneration.service.CatalogService;
import com.interactive_learning_portal.backend.testgeneration.service.MathSymbolCatalogService;
import com.interactive_learning_portal.backend.testgeneration.service.PdfQuestionImportService;
import com.interactive_learning_portal.backend.testgeneration.service.QuestionService;
 
import jakarta.validation.Valid;
 
@RestController
@RequestMapping("/api/teacher/questions")
public class QuestionController {
 
    private final QuestionService questionService;
    private final PdfQuestionImportService pdfQuestionImportService;
    private final MathSymbolCatalogService mathSymbolCatalogService;
    private final FileStorageService fileStorageService;
    private final CatalogService catalogService;
    private final TeacherRepository teacherRepository;
 
    public QuestionController(QuestionService questionService,
                              PdfQuestionImportService pdfQuestionImportService,
                              MathSymbolCatalogService mathSymbolCatalogService,
                              FileStorageService fileStorageService,
                              CatalogService catalogService,
                              TeacherRepository teacherRepository) {
        this.questionService = questionService;
        this.pdfQuestionImportService = pdfQuestionImportService;
        this.mathSymbolCatalogService = mathSymbolCatalogService;
        this.fileStorageService = fileStorageService;
        this.catalogService = catalogService;
        this.teacherRepository = teacherRepository;
    }
 
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateQuestionResponse> createQuestion(
            @Valid @RequestBody CreateQuestionRequest request) {
        applyTeacherIdFromJwt(request);
 
        Question saved = questionService.saveQuestionFromRequest(request);
        return ResponseEntity.ok(questionService.toCreateQuestionResponse(saved, request));
    }
 
    @PostMapping(value = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Question>> createQuestions(
            @RequestBody List<@Valid CreateQuestionRequest> questions) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        if (questions != null) {
            for (CreateQuestionRequest question : questions) {
                if (question == null) {
                    continue;
                }
                if (question.getTeacherId() != null && !question.getTeacherId().equals(resolvedTeacherId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "teacherId does not match authenticated user");
                }
                question.setTeacherId(resolvedTeacherId);
            }
        }
<<<<<<< HEAD
 
        List<Question> saved = questionService.saveQuestions(questions);
=======

        List<Question> saved = questionService.saveQuestionsFromRequests(questions);
>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
        return ResponseEntity.ok(saved);
    }
 
    @PostMapping(value = "/upload-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PdfImportResponse> uploadQuestionsPdf(
            @RequestParam("file") MultipartFile file,
            @RequestParam String subjectName,
            @RequestParam String topicName,
            @RequestParam String chapterName,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(defaultValue = "MEDIUM") Difficulty difficulty,
            @RequestParam(defaultValue = "1") Integer marks,
            @RequestParam(defaultValue = "false") boolean persist) {
<<<<<<< HEAD
        Long resolvedTeacherId = resolveTeacherIdIfAuthenticated();
        if (resolvedTeacherId != null) {
            if (teacherId != null && !teacherId.equals(resolvedTeacherId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "teacherId must match the authenticated teacher"
                );
            }
            teacherId = resolvedTeacherId;
        } else if (persist) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Teacher authentication required to persist questions"
            );
        }
 
=======
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        if (teacherId != null && !teacherId.equals(resolvedTeacherId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "teacherId does not match authenticated user");
        }
        teacherId = resolvedTeacherId;
>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a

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
                difficulty.name(),
                marks,
                teacherId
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
    public ResponseEntity<List<TeacherQuestionView>> getAllQuestions(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long chapterId) {
<<<<<<< HEAD
 
=======
        Long resolvedTeacherId = resolveTeacherIdOrThrow();

>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
        if (subjectId != null && topicId != null && chapterId != null) {
            return ResponseEntity.ok(
                    questionService.getTeacherQuestionsBySubjectTopicAndChapter(
                            resolvedTeacherId,
                            subjectId,
                            topicId,
                            chapterId)
            );
        }
 
        if (subjectId != null && topicId != null) {
            return ResponseEntity.ok(
                    questionService.getTeacherQuestionsBySubjectAndTopic(resolvedTeacherId, subjectId, topicId)
            );
        }
<<<<<<< HEAD
 
        return ResponseEntity.ok(questionService.getAllTeacherQuestions());
=======

        return ResponseEntity.ok(questionService.getAllTeacherQuestions(resolvedTeacherId));
>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
    }
 
    @GetMapping({"/symbols", "/math-symbols"})
    public ResponseEntity<List<MathSymbolCategoryDto>> getMathSymbols() {
        return ResponseEntity.ok(mathSymbolCatalogService.getMathSymbols());
    }
 
    @GetMapping({"/latex-snippets", "/latexSnippets", "/snippets/latex"})
    public ResponseEntity<List<LatexSnippetCategoryDto>> getLatexSnippets() {
        return ResponseEntity.ok(mathSymbolCatalogService.getLatexSnippets());
    }
 
    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageUploadResponse> uploadQuestionImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            return ResponseEntity.badRequest().build();
        }
 
        String filename = fileStorageService.storeFile(file);
        ImageUploadResponse response = new ImageUploadResponse();
        response.setFileName(filename);
        response.setImageUrl("/api/files/" + filename);
        return ResponseEntity.ok(response);
    }
 
    @GetMapping("/number/{questionNumber}")
    public ResponseEntity<TeacherQuestionView> getQuestionByNumber(
            @PathVariable Integer questionNumber) {
<<<<<<< HEAD
 
        TeacherQuestionView question =
                questionService.getTeacherQuestionByNumber(questionNumber);
 
        return ResponseEntity.ok(question);
    }
 
=======
        Long resolvedTeacherId = resolveTeacherIdOrThrow();

        TeacherQuestionView question =
                questionService.getTeacherQuestionByNumber(resolvedTeacherId, questionNumber);

        return ResponseEntity.ok(question);
    }

    @GetMapping("/summary")
    public ResponseEntity<QuestionBankSummaryResponse> getQuestionBankSummary() {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(questionService.getQuestionBankSummary(resolvedTeacherId));
    }

    @GetMapping("/banks")
    public ResponseEntity<List<QuestionBankCardView>> getQuestionBanks() {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(questionService.getTeacherQuestionBanks(resolvedTeacherId));
    }

    @GetMapping("/grouped-by-subject")
    public ResponseEntity<List<TeacherQuestionGroupView>> getQuestionsGroupedBySubject() {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(questionService.getTeacherQuestionsGroupedBySubject(resolvedTeacherId));
    }

>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
    @PutMapping("/{questionText}")
    public ResponseEntity<CreateQuestionResponse> updateQuestionByText(
            @PathVariable String questionText,
            @Valid @RequestBody CreateQuestionRequest request) {
        applyTeacherIdFromJwt(request);
        Question updated = questionService.updateQuestionByText(questionText, request);
        return ResponseEntity.ok(questionService.toCreateQuestionResponse(updated, request));
    }
 
    @DeleteMapping("/{questionText}")
    public ResponseEntity<Void> deleteQuestionByText(@PathVariable String questionText) {
        questionService.deleteQuestionByText(questionText);
        return ResponseEntity.noContent().build();
    }
 
    @PutMapping("/number/{questionNumber}")
    public ResponseEntity<CreateQuestionResponse> updateQuestionByNumber(
            @PathVariable Integer questionNumber,
            @Valid @RequestBody CreateQuestionRequest request) {
        applyTeacherIdFromJwt(request);
        Question updated = questionService.updateQuestionByNumber(questionNumber, request);
        return ResponseEntity.ok(questionService.toCreateQuestionResponse(updated, request));
    }
 
    private void applyTeacherIdFromJwt(CreateQuestionRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        if (request.getTeacherId() != null && !request.getTeacherId().equals(resolvedTeacherId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "teacherId does not match authenticated user");
        }
        request.setTeacherId(resolvedTeacherId);
    }
<<<<<<< HEAD
    private Long resolveTeacherIdIfAuthenticated() {
=======

    private Long resolveTeacherIdOrThrow() {
>>>>>>> ccf9f57502c6dbea175afaae167565ac125ecf9a
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        Long userId = null;
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails userDetails) {
            userId = userDetails.getId();
        }
        String email = authentication.getName();
        if (userId == null && (email != null && !email.isBlank())) {
            userId = teacherRepository.findUserIdByEmail(email).orElse(null);
        }
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unable to resolve user from JWT");
        }
        return teacherRepository.findUserIdByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Teacher profile not found for authenticated user"
                ));
    }
}
