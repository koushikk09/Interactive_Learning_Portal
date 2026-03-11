package com.interactive_learning_portal.backend.testgeneration.service;
 
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
 
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
 
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionOptionRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionOptionResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.TeacherQuestionView;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.enums.ContentFormat;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.util.ContentFormatUtil;
 
@Service
public class QuestionService {
 
    private final QuestionRepository questionRepository;
    private final CatalogService catalogService;
    private final JdbcTemplate jdbcTemplate;
 
    public QuestionService(QuestionRepository questionRepository,
                           CatalogService catalogService,
                           JdbcTemplate jdbcTemplate) {
        this.questionRepository = questionRepository;
        this.catalogService = catalogService;
        this.jdbcTemplate = jdbcTemplate;
    }
 
    public Question saveQuestion(Question question) {
        applyDefaults(question);
        validateQuestionCatalog(question);
        attachQuestionToOptions(question);
        Question saved = questionRepository.save(question);
        enrichNames(saved);
        return saved;
    }
 
    @Transactional
    public List<Question> saveQuestions(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questions list cannot be empty");
        }
        questions.forEach(this::applyDefaults);
        questions.forEach(this::validateQuestionCatalog);
        questions.forEach(this::attachQuestionToOptions);
        List<Question> saved = questionRepository.saveAll(questions);
        saved.forEach(this::enrichNames);
        return saved;
    }
 
    public List<Question> getAllQuestions() {
        List<Question> questions = questionRepository.findAll();
        questions.forEach(this::enrichNames);
        return questions;
    }
 
    public List<TeacherQuestionView> getAllTeacherQuestions() {
        List<Question> questions = getAllQuestions();
        return toTeacherViews(questions);
    }

    public TeacherQuestionView getTeacherQuestionByNumber(Integer questionNumber) {
 
        Question question = resolveQuestionByNumber(questionNumber);
 
        enrichNames(question);
 
        return toTeacherView(question, questionNumber);
    }


   // public TeacherQuestionView getTeacherQuestionByNumber(Integer questionNumber) {
   //     Question question = resolveQuestionByNumber(questionNumber);
   ///     return toTeacherView(question, questionNumber);
  //  }

    public Question saveQuestionFromRequest(CreateQuestionRequest request) {
        validateCreateQuestionRequest(request);
        CatalogIds catalogIds = resolveCatalogIds(request);
 
        Question question = new Question();
        question.setCourseId(Math.toIntExact(catalogIds.getCourseId()));
        question.setSubjectId(Math.toIntExact(catalogIds.getSubjectId()));
        question.setTopicId(Math.toIntExact(catalogIds.getTopicId()));
        question.setChapterId(Math.toIntExact(catalogIds.getChapterId()));
        question.setQuestionText(request.getQuestionText());
        question.setContentFormat(ContentFormatUtil.resolve(request.getContentFormat(), request.getQuestionText()).name());
        question.setQuestionType(request.getQuestionType() == null ? null : request.getQuestionType().name());
        question.setDifficulty(request.getDifficulty() == null ? null : request.getDifficulty().name());
        question.setMarks(request.getMarks());
        question.setHint(request.getHint());
        question.setStatus(request.getStatus());
        question.setOptions(toOptionEntities(request.getOptions()));
 
        return saveQuestion(question);
    }
 
    public CreateQuestionResponse toCreateQuestionResponse(Question question, CreateQuestionRequest request) {
        CreateQuestionResponse response = new CreateQuestionResponse();
        response.setQuestionNumber(resolveQuestionNumber(question));
        response.setCourseName(
                question.getCourseName() != null ? question.getCourseName() : request.getCourseName()
        );
        response.setSubjectName(question.getSubjectName());
        response.setTopicName(question.getTopicName());
        response.setChapterName(question.getChapterName());
        response.setQuestionText(question.getQuestionText());
        ContentFormat resolvedFormat = ContentFormatUtil.resolve(
                request == null ? null : request.getContentFormat(),
                question.getQuestionText()
        );
        response.setContentFormat(resolvedFormat.name());
        response.setQuestionType(question.getQuestionType());
        response.setDifficulty(question.getDifficulty());
        response.setMarks(question.getMarks());
        response.setHint(question.getHint());
        if (request != null) {
            response.setStatus(request.getStatus());
            response.setSolution(request.getSolution());
        } else {
            response.setStatus(null);
            response.setSolution(null);
        }
        response.setOptions(
                question.getOptions() == null ? Collections.emptyList() : question.getOptions().stream()
                        .map(this::toOptionResponse)
                        .collect(Collectors.toList())
        );
        return response;
    }
 
    public List<Question> getQuestionsBySubjectAndTopic(Long subjectId, Long topicId) {
        catalogService.validateSubjectAndTopic(subjectId, topicId);
        List<Question> questions = questionRepository.findBySubjectIdAndTopicId(subjectId, topicId);
        questions.forEach(this::enrichNames);
        return questions;
    }
 
    public List<Question> getQuestionsBySubjectTopicAndChapter(Long subjectId,
                                                               Long topicId,
                                                               Long chapterId) {
        catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        List<Question> questions =
                questionRepository.findBySubjectIdAndTopicIdAndChapterId(subjectId, topicId, Math.toIntExact(chapterId));
        questions.forEach(this::enrichNames);
        return questions;
    }
 
    public List<TeacherQuestionView> getTeacherQuestionsBySubjectAndTopic(Long subjectId, Long topicId) {
        return toTeacherViews(getQuestionsBySubjectAndTopic(subjectId, topicId));
    }
 
    public List<TeacherQuestionView> getTeacherQuestionsBySubjectTopicAndChapter(Long subjectId,
                                                                                 Long topicId,
                                                                                 Long chapterId) {
        return toTeacherViews(getQuestionsBySubjectTopicAndChapter(subjectId, topicId, chapterId));
    }
 
    public Question updateQuestionByText(String questionText, CreateQuestionRequest request) {
        if (isBlank(questionText)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionText path value is required");
        }
        Question existing = questionRepository.findByQuestionTextIgnoreCase(questionText.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
 
        validateCreateQuestionRequest(request);
        CatalogIds catalogIds = resolveCatalogIds(request);


        existing.setCreatedBy(request.getTeacherId());

        existing.setCourseId(Math.toIntExact(catalogIds.getCourseId()));
        existing.setSubjectId(Math.toIntExact(catalogIds.getSubjectId()));
        existing.setTopicId(Math.toIntExact(catalogIds.getTopicId()));
        existing.setChapterId(Math.toIntExact(catalogIds.getChapterId()));
        existing.setQuestionText(request.getQuestionText());
        existing.setContentFormat(ContentFormatUtil.resolve(request.getContentFormat(), request.getQuestionText()).name());
        existing.setQuestionType(request.getQuestionType() == null ? null : request.getQuestionType().name());
        existing.setDifficulty(request.getDifficulty() == null ? null : request.getDifficulty().name());
        existing.setMarks(request.getMarks());
        existing.setHint(request.getHint());
        existing.setStatus(request.getStatus());
        existing.setOptions(toOptionEntities(request.getOptions()));
 
        return saveQuestion(existing);
    }
   
 
    public Question updateQuestionByNumber(Integer questionNumber, CreateQuestionRequest request) {
        if (questionNumber == null || questionNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionNumber must be at least 1");
        }
        Question existing = resolveQuestionByNumber(questionNumber);
 
        validateCreateQuestionRequest(request);
        CatalogIds catalogIds = resolveCatalogIds(request);



        existing.setCreatedBy(request.getTeacherId());

        existing.setCourseId(Math.toIntExact(catalogIds.getCourseId()));
        existing.setSubjectId(Math.toIntExact(catalogIds.getSubjectId()));
        existing.setTopicId(Math.toIntExact(catalogIds.getTopicId()));
        existing.setChapterId(Math.toIntExact(catalogIds.getChapterId()));
        existing.setQuestionText(request.getQuestionText());
        existing.setContentFormat(ContentFormatUtil.resolve(request.getContentFormat(), request.getQuestionText()).name());
        existing.setQuestionType(request.getQuestionType() == null ? null : request.getQuestionType().name());
        existing.setDifficulty(request.getDifficulty() == null ? null : request.getDifficulty().name());
        existing.setMarks(request.getMarks());
        existing.setHint(request.getHint());
        existing.setStatus(request.getStatus());
        existing.setOptions(toOptionEntities(request.getOptions()));
 
        return saveQuestion(existing);
    }
 
    public void deleteQuestionByText(String questionText) {
        if (isBlank(questionText)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionText path value is required");
        }
        Question existing = questionRepository.findByQuestionTextIgnoreCase(questionText.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        questionRepository.delete(existing);
    }
 
    public void deleteQuestionByNumber(Integer questionNumber) {
        if (questionNumber == null || questionNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionNumber must be at least 1");
        }
        questionRepository.delete(resolveQuestionByNumber(questionNumber));
    }
 
    private void attachQuestionToOptions(Question question) {
        if (question.getOptions() == null) {
            return;
        }
        for (QuestionOption option : question.getOptions()) {
            option.setQuestion(question);
        }
    }
 
    private void validateQuestionCatalog(Question question) {
        if (question.getSubjectId() == null || question.getTopicId() == null || question.getChapterId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId, topicId and chapterId are required");
        }
        catalogService.validateSubjectTopicAndChapter(
                question.getSubjectId().longValue(),
                question.getTopicId().longValue(),
                question.getChapterId().longValue()
        );
    }
 
    private void applyDefaults(Question question) {
        if (question.getCourseId() == null) {
            if (question.getSubjectId() != null) {
                question.setCourseId(resolveCourseId(null, question.getSubjectId().longValue()).intValue());
            }
        }
        if (question.getExamId() == null) {
            question.setExamId(resolveExamId(question.getSubjectId()));
        }
        if (question.getCourseId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to resolve valid courseId for question");
        }
        if (question.getCreatedBy() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
    }
 
    private void enrichNames(Question question) {
        if (question == null) {
            return;
        }
        if (question.getCourseId() != null) {
            question.setCourseName(
                    jdbcTemplate.query(
                            "SELECT title FROM courses WHERE id = ?",
                            rs -> rs.next() ? rs.getString("title") : null,
                            question.getCourseId()
                    )
            );
        }
        if (question.getSubjectId() != null) {
            question.setSubjectName(
                    jdbcTemplate.query(
                            "SELECT name FROM subjects WHERE id = ?",
                            rs -> rs.next() ? rs.getString("name") : null,
                            question.getSubjectId()
                    )
            );
        }
        if (question.getTopicId() != null) {
            question.setTopicName(
                    jdbcTemplate.query(
                            "SELECT name FROM topics WHERE id = ?",
                            rs -> rs.next() ? rs.getString("name") : null,
                            question.getTopicId()
                    )
            );
        }
        if (question.getChapterId() != null) {
            question.setChapterName(
                    jdbcTemplate.query(
                            "SELECT name FROM chapters WHERE id = ?",
                            rs -> rs.next() ? rs.getString("name") : null,
                            question.getChapterId()
                    )
            );
        }
    }
 
    private void validateCreateQuestionRequest(CreateQuestionRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request body is required");
        }
        if (isBlank(request.getCourseName())
                || isBlank(request.getSubjectName())
                || isBlank(request.getTopicName())
                || isBlank(request.getChapterName())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "courseName, subjectName, topicName and chapterName are required"
            );
        }
        if (request.getTeacherId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
    }
 
    private CatalogIds resolveCatalogIds(CreateQuestionRequest request) {
        CatalogService.CatalogContext catalog = catalogService.resolveCatalogContext(
                null,
                null,
                null,
                request.getSubjectName(),
                request.getTopicName(),
                request.getChapterName()
        );
 
        Long resolvedCourseId = resolveCourseId(
                request.getCourseName(),
                catalog.subjectId()
        );
 
        return new CatalogIds(
                resolvedCourseId,
                catalog.subjectId(),
                catalog.topicId(),
                catalog.chapterId()
        );
    }
 
    private Long resolveCourseId(String courseName, Long subjectId) {
        if (!isBlank(courseName)) {
            List<Long> courseIds = jdbcTemplate.query(
                    "SELECT id FROM courses WHERE LOWER(TRIM(title)) = LOWER(TRIM(?)) LIMIT 1",
                    (rs, rowNum) -> rs.getLong("id"),
                    courseName.trim()
            );
            if (!courseIds.isEmpty()) {
                return courseIds.get(0);
            }
        }
 
        List<Long> courseIdsFromSubject = jdbcTemplate.query(
                "SELECT id FROM courses WHERE subject_id = ? ORDER BY id LIMIT 1",
                (rs, rowNum) -> rs.getLong("id"),
                subjectId
        );
        if (!courseIdsFromSubject.isEmpty()) {
            return courseIdsFromSubject.get(0);
        }
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No valid course found for the selected subject. Create a course for this subject first."
        );
    }
 
    private Integer resolveExamId(Integer subjectId) {
        if (subjectId != null) {
            Integer subjectExamId = jdbcTemplate.query(
                    "SELECT exam_id FROM subjects WHERE id = ? LIMIT 1",
                    rs -> rs.next() ? rs.getInt("exam_id") : null,
                    subjectId
            );
            if (subjectExamId != null) {
                return subjectExamId;
            }
        }
        Integer fallbackExamId = jdbcTemplate.query(
                "SELECT id FROM exams ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("id") : null
        );
        if (fallbackExamId != null) {
            return fallbackExamId;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to resolve examId for question");
    }
 
    private List<QuestionOption> toOptionEntities(List<QuestionOptionRequest> options) {
        if (options == null) {
            return new ArrayList<>();
        }
        return options.stream()
                .map(option -> {
                    if (isBlank(option.getOptionText()) && isBlank(option.getOptionImageUrl())) {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Each option must include optionText or optionImageUrl"
                        );
                    }
                    QuestionOption entity = new QuestionOption();
                    entity.setOptionText(isBlank(option.getOptionText()) ? null : option.getOptionText().trim());
                    entity.setOptionImageUrl(isBlank(option.getOptionImageUrl()) ? null : option.getOptionImageUrl().trim());
                    entity.setCorrect(option.isCorrect());
                    return entity;
                })
                .collect(Collectors.toList());
    }
 
    private QuestionOptionResponse toOptionResponse(QuestionOption option) {
        QuestionOptionResponse response = new QuestionOptionResponse();
        response.setOptionText(option.getOptionText());
        response.setOptionImageUrl(option.getOptionImageUrl());
        response.setCorrect(option.isCorrect());
        return response;
    }
 
    private List<TeacherQuestionView> toTeacherViews(List<Question> questions) {
        List<Question> ordered = questions.stream()
                .sorted((q1, q2) -> {
                    Long id1 = q1.getId();
                    Long id2 = q2.getId();
                    if (id1 == null && id2 == null) {
                        return 0;
                    }
                    if (id1 == null) {
                        return 1;
                    }
                    if (id2 == null) {
                        return -1;
                    }
                    return id1.compareTo(id2);
                })
                .collect(Collectors.toList());
 
        return java.util.stream.IntStream.range(0, ordered.size())
                .mapToObj(i -> toTeacherView(ordered.get(i), i + 1))
                .collect(Collectors.toList());
    }
 
    private TeacherQuestionView toTeacherView(Question question, int questionNumber) {
        TeacherQuestionView view = new TeacherQuestionView();
        view.setQuestionNumber(questionNumber);
        view.setCourseName(question.getCourseName());
        view.setSubjectName(question.getSubjectName());
        view.setChapterName(question.getChapterName());
        view.setTopicName(question.getTopicName());
        view.setQuestionText(question.getQuestionText());
        ContentFormat contentFormat = ContentFormatUtil.resolve(parseContentFormat(question.getContentFormat()),
                question.getQuestionText());
        view.setContentFormat(contentFormat.name());
        view.setMarks(question.getMarks());
        view.setDifficulty(question.getDifficulty());
        view.setQuestionType(question.getQuestionType());
        view.setHint(question.getHint());
        view.setStatus(question.getStatus());
        view.setOptions(
                question.getOptions() == null ? Collections.emptyList() : question.getOptions().stream()
                        .map(this::toOptionResponse)
                        .collect(Collectors.toList())
        );
        return view;
    }
 
    private Question resolveQuestionByNumber(Integer questionNumber) {
        List<Question> ordered = getAllQuestions().stream()
                .sorted((q1, q2) -> {
                    Long id1 = q1.getId();
                    Long id2 = q2.getId();
                    if (id1 == null && id2 == null) {
                        return 0;
                    }
                    if (id1 == null) {
                        return 1;
                    }
                    if (id2 == null) {
                        return -1;
                    }
                    return id1.compareTo(id2);
                })
                .collect(Collectors.toList());
        if (questionNumber > ordered.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "questionNumber " + questionNumber + " is out of range. Total questions: " + ordered.size()
            );
        }
        return ordered.get(questionNumber - 1);
    }
 
    private boolean isBlank(String value) {
        return Optional.ofNullable(value).map(String::trim).orElse("").isEmpty();
    }
 
    private Integer resolveQuestionNumber(Question question) {
        if (question == null || question.getId() == null) {
            return null;
        }
        String sql = "SELECT qn.question_number " +
                "FROM (" +
                "    SELECT id, ROW_NUMBER() OVER (ORDER BY id) AS question_number " +
                "    FROM questions " +
                ") qn " +
                "WHERE qn.id = ?";
        return jdbcTemplate.query(
                sql,
                rs -> rs.next() ? rs.getInt("question_number") : null,
                question.getId());
    }
 
    private ContentFormat parseContentFormat(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ContentFormat.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
 
    private static class CatalogIds {
        private final Long courseId;
        private final Long subjectId;
        private final Long topicId;
        private final Long chapterId;
 
        private CatalogIds(Long courseId, Long subjectId, Long topicId, Long chapterId) {
            this.courseId = courseId;
            this.subjectId = subjectId;
            this.topicId = topicId;
            this.chapterId = chapterId;
        }
 
        public Long getCourseId() {
            return courseId;
        }
 
        public Long getSubjectId() {
            return subjectId;
        }
 
        public Long getTopicId() {
            return topicId;
        }
 
        public Long getChapterId() {
            return chapterId;
        }
    }
}
 