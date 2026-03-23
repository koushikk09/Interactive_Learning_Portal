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
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionPageResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionOptionResponse;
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

        List<Question> saved = questionService.saveQuestionsFromRequests(questions);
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
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        if (teacherId != null && !teacherId.equals(resolvedTeacherId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "teacherId does not match authenticated user");
        }
        teacherId = resolvedTeacherId;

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
    public ResponseEntity<QuestionPageResponse> getAllQuestions(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(defaultValue = "true") boolean includeOptions,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();

        if (subjectId == null || topicId == null || chapterId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "subjectId, topicId, and chapterId are required to view questions"
            );
        }

        return ResponseEntity.ok(
                questionService.getTeacherQuestionsBySubjectTopicAndChapterPaged(
                        resolvedTeacherId,
                        subjectId,
                        topicId,
                        chapterId,
                        includeOptions,
                        page,
                        size)
        );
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
 
        String storedPath = fileStorageService.storeFile(file);
        String imageUrl = normalizeFileUrl(storedPath);
        ImageUploadResponse response = new ImageUploadResponse();
        response.setFileName(extractFileName(imageUrl));
        response.setImageUrl(imageUrl);
        return ResponseEntity.ok(response);
    }
 
    @GetMapping("/{questionId:\\d+}")
    public ResponseEntity<TeacherQuestionView> getQuestionById(
            @PathVariable Long questionId) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();

        TeacherQuestionView question =
                questionService.getTeacherQuestionById(resolvedTeacherId, questionId);

        return ResponseEntity.ok(question);
    }

    @GetMapping("/{questionId:\\d+}/options")
    public ResponseEntity<List<QuestionOptionResponse>> getQuestionOptionsById(
            @PathVariable Long questionId) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(
                questionService.getTeacherQuestionOptionsById(resolvedTeacherId, questionId)
        );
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

    @PutMapping("/{questionId:\\d+}")
    public ResponseEntity<CreateQuestionResponse> updateQuestionById(
            @PathVariable Long questionId,
            @Valid @RequestBody CreateQuestionRequest request) {
        Long resolvedTeacherId = applyTeacherIdFromJwt(request);
        Question updated = questionService.updateQuestionById(resolvedTeacherId, questionId, request);
        return ResponseEntity.ok(questionService.toCreateQuestionResponse(updated, request));
    }

    @DeleteMapping("/{questionId:\\d+}")
    public ResponseEntity<Void> deleteQuestionById(@PathVariable Long questionId) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        questionService.deleteQuestionById(resolvedTeacherId, questionId);
        return ResponseEntity.noContent().build();
    }

    private Long applyTeacherIdFromJwt(CreateQuestionRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        if (request.getTeacherId() != null && !request.getTeacherId().equals(resolvedTeacherId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "teacherId does not match authenticated user");
        }
        request.setTeacherId(resolvedTeacherId);
        return resolvedTeacherId;
    }

    private Long resolveTeacherIdOrThrow() {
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
        return teacherRepository.findUserIdByUserId(userId).orElse(userId);
    }

    private String normalizeFileUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        String prefix = "/api/files/";
        int lastIndex = trimmed.lastIndexOf(prefix);
        if (lastIndex >= 0) {
            String tail = trimmed.substring(lastIndex + prefix.length());
            return prefix + tail;
        }
        return prefix + trimmed;
    }

    private String extractFileName(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        int lastSlash = value.lastIndexOf('/');
        return lastSlash >= 0 ? value.substring(lastSlash + 1) : value;
    }
}
