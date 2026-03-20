package com.interactive_learning_portal.backend.testgeneration.service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Collectors;
 
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
 
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateQuestionResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionOptionRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionOptionResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionBankCardView;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionBankSummaryResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.TeacherQuestionGroupView;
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

    public List<TeacherQuestionView> getAllTeacherQuestions(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        List<Question> questions = questionRepository.findByCreatedBy(teacherId);
        Set<Long> allowedSubjectIds = resolveAllowedSubjectIds(teacherId);
        if (!allowedSubjectIds.isEmpty()) {
            questions = questions.stream()
                    .filter(q -> q.getSubjectId() != null
                            && allowedSubjectIds.contains(q.getSubjectId().longValue()))
                    .collect(Collectors.toList());
        }
        questions.forEach(this::enrichNames);
        return toTeacherViews(questions);
    }

    public List<TeacherQuestionGroupView> getTeacherQuestionsGroupedBySubject(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        List<Question> questions = questionRepository.findByCreatedBy(teacherId);
        Set<Long> allowedSubjectIds = resolveAllowedSubjectIds(teacherId);
        if (!allowedSubjectIds.isEmpty()) {
            questions = questions.stream()
                    .filter(q -> q.getSubjectId() != null
                            && allowedSubjectIds.contains(q.getSubjectId().longValue()))
                    .collect(Collectors.toList());
        }
        questions.forEach(this::enrichNames);

        Map<Long, List<Question>> grouped = questions.stream()
                .filter(q -> q.getSubjectId() != null)
                .collect(Collectors.groupingBy(
                        q -> q.getSubjectId().longValue(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<TeacherQuestionGroupView> result = new ArrayList<>();
        for (Map.Entry<Long, List<Question>> entry : grouped.entrySet()) {
            List<Question> subjectQuestions = entry.getValue().stream()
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

            List<TeacherQuestionView> views = IntStream.range(0, subjectQuestions.size())
                    .mapToObj(i -> toTeacherView(subjectQuestions.get(i), i + 1))
                    .collect(Collectors.toList());

            TeacherQuestionGroupView group = new TeacherQuestionGroupView();
            group.setSubjectId(entry.getKey());
            String subjectName = subjectQuestions.isEmpty() ? null : subjectQuestions.get(0).getSubjectName();
            group.setSubjectName(subjectName);
            group.setQuestions(views);
            result.add(group);
        }

        return result;
    }

    public QuestionBankSummaryResponse getQuestionBankSummary(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        SubjectFilter subjectFilter = buildSubjectFilter("q", teacherId);

        Long totalQuestions = jdbcTemplate.query(
                "SELECT COUNT(*) AS cnt FROM questions q WHERE q.created_by = ?"
                        + subjectFilter.whereClause(),
                rs -> rs.next() ? rs.getLong("cnt") : 0L,
                subjectFilter.params()
        );

        Long questionBanks = jdbcTemplate.query(
                "SELECT COUNT(DISTINCT subject_id, topic_id, chapter_id) AS cnt " +
                        "FROM questions q WHERE q.created_by = ?"
                        + subjectFilter.whereClause(),
                rs -> rs.next() ? rs.getLong("cnt") : 0L,
                subjectFilter.params()
        );

        Long subjects = jdbcTemplate.query(
                "SELECT COUNT(DISTINCT subject_id) AS cnt FROM questions q WHERE q.created_by = ?"
                        + subjectFilter.whereClause(),
                rs -> rs.next() ? rs.getLong("cnt") : 0L,
                subjectFilter.params()
        );

        List<QuestionBankCardView> banks = fetchQuestionBankCards(teacherId, subjectFilter.allowedSubjectIds());

        QuestionBankSummaryResponse response = new QuestionBankSummaryResponse();
        response.setTotalQuestions(totalQuestions);
        response.setQuestionBanks(questionBanks);
        response.setSubjects(subjects);
        response.setBanks(banks);
        return response;
    }

    public List<QuestionBankCardView> getTeacherQuestionBanks(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        Set<Long> allowedSubjectIds = resolveAllowedSubjectIds(teacherId);
        return fetchQuestionBankCards(teacherId, allowedSubjectIds);
    }

    public TeacherQuestionView getTeacherQuestionByNumber(Integer questionNumber) {
 
        Question question = resolveQuestionByNumber(questionNumber);
 
        enrichNames(question);
 
        return toTeacherView(question, questionNumber);
    }

    public TeacherQuestionView getTeacherQuestionByNumber(Long teacherId, Integer questionNumber) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        Question question = resolveTeacherQuestionByNumber(teacherId, questionNumber);
        enrichNames(question);
        return toTeacherView(question, questionNumber);
    }
    public Question saveQuestionFromRequest(CreateQuestionRequest request) {
        Question question = buildQuestionFromRequest(request);
        return saveQuestion(question);
    }

    @Transactional
    public List<Question> saveQuestionsFromRequests(List<CreateQuestionRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questions list cannot be empty");
        }
        List<Question> questions = requests.stream()
                .map(this::buildQuestionFromRequest)
                .collect(Collectors.toList());
        return saveQuestions(questions);
    }

    public CreateQuestionResponse toCreateQuestionResponse(Question question, CreateQuestionRequest request) {
        CreateQuestionResponse response = new CreateQuestionResponse();
        response.setQuestionNumber(resolveQuestionNumber(question));
        response.setCourseName(question.getCourseName());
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

    public List<TeacherQuestionView> getTeacherQuestionsBySubjectAndTopic(Long teacherId,
                                                                          Long subjectId,
                                                                          Long topicId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        validateSubjectAllowed(teacherId, subjectId);
        catalogService.validateSubjectAndTopic(subjectId, topicId);
        List<Question> questions = questionRepository.findByCreatedByAndSubjectIdAndTopicId(
                teacherId, subjectId, topicId);
        questions.forEach(this::enrichNames);
        return toTeacherViews(questions);
    }

    public List<TeacherQuestionView> getTeacherQuestionsBySubjectTopicAndChapter(Long teacherId,
                                                                                 Long subjectId,
                                                                                 Long topicId,
                                                                                 Long chapterId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        validateSubjectAllowed(teacherId, subjectId);
        catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        List<Question> questions = questionRepository.findByCreatedByAndSubjectIdAndTopicIdAndChapterId(
                teacherId,
                subjectId,
                topicId,
                Math.toIntExact(chapterId)
        );
        questions.forEach(this::enrichNames);
        return toTeacherViews(questions);
    }

    public Question updateQuestionByText(Long teacherId, String questionText, CreateQuestionRequest request) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (isBlank(questionText)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionText path value is required");
        }
        Question existing = questionRepository.findByCreatedByAndQuestionTextIgnoreCase(teacherId, questionText.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
 
        validateCreateQuestionRequest(request);
        CatalogIds catalogIds = resolveCatalogIds(request);

        existing.setCourseId(Math.toIntExact(catalogIds.getCourseId()));
        if (request.getExamId() != null) {
            existing.setExamId(Math.toIntExact(request.getExamId()));
        } else if (!isBlank(request.getExamName())) {
            existing.setExamId(resolveExamIdByName(request.getExamName()));
        }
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
        replaceOptions(existing, toOptionEntities(request.getOptions()));

        return saveQuestion(existing);
    }

    public Question updateQuestionByNumber(Long teacherId, Integer questionNumber, CreateQuestionRequest request) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (questionNumber == null || questionNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionNumber must be at least 1");
        }
        Question existing = resolveTeacherQuestionByNumber(teacherId, questionNumber);

        validateCreateQuestionRequest(request);
        CatalogIds catalogIds = resolveCatalogIds(request);

        existing.setCourseId(Math.toIntExact(catalogIds.getCourseId()));
        if (request.getExamId() != null) {
            existing.setExamId(Math.toIntExact(request.getExamId()));
        } else if (!isBlank(request.getExamName())) {
            existing.setExamId(resolveExamIdByName(request.getExamName()));
        }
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
        replaceOptions(existing, toOptionEntities(request.getOptions()));

        return saveQuestion(existing);
    }

    public void deleteQuestionByText(Long teacherId, String questionText) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (isBlank(questionText)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionText path value is required");
        }
        Question existing = questionRepository.findByQuestionTextIgnoreCase(questionText.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        if (existing.getCreatedBy() != null && !existing.getCreatedBy().equals(teacherId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can delete only your own questions");
        }
        deleteQuestionWithDependencies(existing);
    }
 
    public void deleteQuestionByNumber(Integer questionNumber) {
        if (questionNumber == null || questionNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionNumber must be at least 1");
        }
        deleteQuestionWithDependencies(resolveQuestionByNumber(questionNumber));
    }

    public void deleteQuestionByNumber(Long teacherId, Integer questionNumber) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (questionNumber == null || questionNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionNumber must be at least 1");
        }
        deleteQuestionWithDependencies(resolveTeacherQuestionByNumber(teacherId, questionNumber));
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
        if (question.getExamId() != null) {
            question.setExamName(
                    jdbcTemplate.query(
                            "SELECT name FROM exams WHERE id = ?",
                            rs -> rs.next() ? rs.getString("name") : null,
                            question.getExamId()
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
        boolean hasIds = request.getSubjectId() != null
                && request.getTopicId() != null
                && request.getChapterId() != null;
        boolean hasNames = !isBlank(request.getSubjectName())
                && !isBlank(request.getTopicName())
                && !isBlank(request.getChapterName());
        if (!hasIds && !hasNames) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide subjectId/topicId/chapterId or subjectName/topicName/chapterName"
            );
        }

        if (request.getQuestionType() != null) {
            switch (request.getQuestionType()) {
                case MCQ, MSQ, BOOLEAN -> {
                    if (request.getOptions() == null || request.getOptions().isEmpty()) {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "options are required for " + request.getQuestionType()
                        );
                    }
                }
                case NUMERICAL, SUBJECTIVE -> {
                    // options are optional for these types
                }
            }
        }
    }
 
    private CatalogIds resolveCatalogIds(CreateQuestionRequest request) {
        CatalogService.CatalogContext catalog = catalogService.resolveCatalogContext(
                request.getSubjectId(),
                request.getTopicId(),
                request.getChapterId(),
                request.getSubjectName(),
                request.getTopicName(),
                request.getChapterName()
        );

        Long resolvedCourseId = request.getCourseId() != null
                ? request.getCourseId()
                : resolveCourseId(null, catalog.subjectId());

        return new CatalogIds(
                resolvedCourseId,
                catalog.subjectId(),
                catalog.topicId(),
                catalog.chapterId()
        );
    }

    private Question buildQuestionFromRequest(CreateQuestionRequest request) {
        validateCreateQuestionRequest(request);
        CatalogIds catalogIds = resolveCatalogIds(request);

        Question question = new Question();
        if (request.getTeacherId() != null) {
            question.setCreatedBy(request.getTeacherId());
        }
        question.setCourseId(Math.toIntExact(catalogIds.getCourseId()));
        if (request.getExamId() != null) {
            question.setExamId(Math.toIntExact(request.getExamId()));
        } else if (!isBlank(request.getExamName())) {
            question.setExamId(resolveExamIdByName(request.getExamName()));
        }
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

        return question;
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

    private Integer resolveExamIdByName(String examName) {
        if (isBlank(examName)) {
            return null;
        }
        List<Integer> ids = jdbcTemplate.query(
                "SELECT id FROM exams WHERE LOWER(TRIM(name)) = LOWER(TRIM(?)) LIMIT 1",
                (rs, rowNum) -> rs.getInt("id"),
                examName.trim()
        );
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        String normalizedInput = normalizeExamToken(examName);
        List<Integer> normalized = jdbcTemplate.query(
                "SELECT id FROM exams WHERE UPPER(REPLACE(REPLACE(REPLACE(name, ' ', ''), '-', ''), '_', '')) = ?",
                (rs, rowNum) -> rs.getInt("id"),
                normalizedInput
        );
        if (!normalized.isEmpty()) {
            return normalized.get(0);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid examName: " + examName);
    }

    private String normalizeExamToken(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    private List<QuestionOption> toOptionEntities(List<QuestionOptionRequest> options) {
        if (options == null) {
            return new ArrayList<>();
        }
        return options.stream()
                .map(option -> {
                    QuestionOption entity = new QuestionOption();
                    entity.setOptionText(option.getOptionText());
                    entity.setOptionImageUrl(option.getOptionImageUrl());
                    entity.setCorrect(option.isCorrect());
                    return entity;
                })
                .collect(Collectors.toList());
    }

    private void replaceOptions(Question question, List<QuestionOption> newOptions) {
        List<QuestionOption> current = question.getOptions();
        if (current == null) {
            question.setOptions(new ArrayList<>());
            current = question.getOptions();
        } else {
            current.clear();
        }
        if (newOptions != null && !newOptions.isEmpty()) {
            current.addAll(newOptions);
        }
        attachQuestionToOptions(question);
    }

    private void deleteQuestionWithDependencies(Question question) {
        if (question == null || question.getId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found");
        }
        jdbcTemplate.update("DELETE FROM test_questions WHERE question_id = ?", question.getId());
        questionRepository.delete(question);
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
        view.setCourseId(question.getCourseId());
        view.setExamId(question.getExamId());
        view.setSubjectId(question.getSubjectId());
        view.setTopicId(question.getTopicId());
        view.setChapterId(question.getChapterId());
        view.setCourseName(question.getCourseName());
        view.setExamName(question.getExamName());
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

    private Question resolveTeacherQuestionByNumber(Long teacherId, Integer questionNumber) {
        List<Question> ordered = questionRepository.findByCreatedBy(teacherId).stream()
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

    private List<QuestionBankCardView> fetchQuestionBankCards(Long teacherId, Set<Long> allowedSubjectIds) {
        Map<GroupKey, Map<String, Long>> difficultyCounts = fetchDifficultyCounts(teacherId, allowedSubjectIds);

        String sqlWithDates = "SELECT q.subject_id, s.name AS subject_name, " +
                "q.topic_id, t.name AS topic_name, " +
                "q.chapter_id, c.name AS chapter_name, " +
                "COUNT(*) AS question_count, " +
                "MAX(COALESCE(q.updated_at, q.created_at)) AS last_updated " +
                "FROM questions q " +
                "JOIN subjects s ON s.id = q.subject_id " +
                "JOIN topics t ON t.id = q.topic_id " +
                "JOIN chapters c ON c.id = q.chapter_id " +
                "WHERE q.created_by = ? " +
                buildInClause("q.subject_id", allowedSubjectIds) +
                "GROUP BY q.subject_id, s.name, q.topic_id, t.name, q.chapter_id, c.name " +
                "ORDER BY last_updated DESC, q.chapter_id";

        String sqlWithoutDates = "SELECT q.subject_id, s.name AS subject_name, " +
                "q.topic_id, t.name AS topic_name, " +
                "q.chapter_id, c.name AS chapter_name, " +
                "COUNT(*) AS question_count " +
                "FROM questions q " +
                "JOIN subjects s ON s.id = q.subject_id " +
                "JOIN topics t ON t.id = q.topic_id " +
                "JOIN chapters c ON c.id = q.chapter_id " +
                "WHERE q.created_by = ? " +
                buildInClause("q.subject_id", allowedSubjectIds) +
                "GROUP BY q.subject_id, s.name, q.topic_id, t.name, q.chapter_id, c.name " +
                "ORDER BY question_count DESC, q.chapter_id";

        try {
            return jdbcTemplate.query(sqlWithDates, (rs, rowNum) -> {
                QuestionBankCardView view = new QuestionBankCardView();
                view.setSubjectId(rs.getLong("subject_id"));
                view.setSubjectName(rs.getString("subject_name"));
                view.setTopicId(rs.getLong("topic_id"));
                view.setTopicName(rs.getString("topic_name"));
                view.setChapterId(rs.getLong("chapter_id"));
                view.setChapterName(rs.getString("chapter_name"));
                view.setQuestionCount(rs.getLong("question_count"));
                view.setLastUpdated(formatLastUpdated(rs.getObject("last_updated")));
                view.setDifficulty(resolveDominantDifficulty(difficultyCounts, view));
                return view;
            }, buildParams(teacherId, allowedSubjectIds));
        } catch (BadSqlGrammarException ex) {
            return jdbcTemplate.query(sqlWithoutDates, (rs, rowNum) -> {
                QuestionBankCardView view = new QuestionBankCardView();
                view.setSubjectId(rs.getLong("subject_id"));
                view.setSubjectName(rs.getString("subject_name"));
                view.setTopicId(rs.getLong("topic_id"));
                view.setTopicName(rs.getString("topic_name"));
                view.setChapterId(rs.getLong("chapter_id"));
                view.setChapterName(rs.getString("chapter_name"));
                view.setQuestionCount(rs.getLong("question_count"));
                view.setLastUpdated(null);
                view.setDifficulty(resolveDominantDifficulty(difficultyCounts, view));
                return view;
            }, buildParams(teacherId, allowedSubjectIds));
        }
    }

    private Map<GroupKey, Map<String, Long>> fetchDifficultyCounts(Long teacherId, Set<Long> allowedSubjectIds) {
        String sql = "SELECT subject_id, topic_id, chapter_id, difficulty, COUNT(*) AS cnt " +
                "FROM questions WHERE created_by = ? " +
                buildInClause("subject_id", allowedSubjectIds) +
                "GROUP BY subject_id, topic_id, chapter_id, difficulty";

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, buildParams(teacherId, allowedSubjectIds));
        Map<GroupKey, Map<String, Long>> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Long subjectId = ((Number) row.get("subject_id")).longValue();
            Long topicId = ((Number) row.get("topic_id")).longValue();
            Long chapterId = ((Number) row.get("chapter_id")).longValue();
            String difficulty = row.get("difficulty") == null ? null : row.get("difficulty").toString();
            Long count = ((Number) row.get("cnt")).longValue();

            GroupKey key = new GroupKey(subjectId, topicId, chapterId);
            result.computeIfAbsent(key, k -> new HashMap<>());
            if (difficulty != null) {
                result.get(key).put(difficulty, count);
            }
        }
        return result;
    }

    private String resolveDominantDifficulty(Map<GroupKey, Map<String, Long>> counts,
                                             QuestionBankCardView view) {
        GroupKey key = new GroupKey(view.getSubjectId(), view.getTopicId(), view.getChapterId());
        Map<String, Long> difficultyCounts = counts.get(key);
        if (difficultyCounts == null || difficultyCounts.isEmpty()) {
            return null;
        }
        return difficultyCounts.entrySet().stream()
                .max(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                        .thenComparing(Map.Entry::getKey))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private String formatLastUpdated(Object value) {
        if (value instanceof Timestamp ts) {
            LocalDate date = ts.toLocalDateTime().toLocalDate();
            return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
        return null;
    }

    private static class GroupKey {
        private final Long subjectId;
        private final Long topicId;
        private final Long chapterId;

        private GroupKey(Long subjectId, Long topicId, Long chapterId) {
            this.subjectId = subjectId;
            this.topicId = topicId;
            this.chapterId = chapterId;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            GroupKey other = (GroupKey) obj;
            return subjectId.equals(other.subjectId)
                    && topicId.equals(other.topicId)
                    && chapterId.equals(other.chapterId);
        }

        @Override
        public int hashCode() {
            int result = subjectId.hashCode();
            result = 31 * result + topicId.hashCode();
            result = 31 * result + chapterId.hashCode();
            return result;
        }
    }

    private void validateSubjectAllowed(Long teacherId, Long subjectId) {
        if (subjectId == null) {
            return;
        }
        Set<Long> allowed = resolveAllowedSubjectIds(teacherId);
        if (!allowed.isEmpty() && !allowed.contains(subjectId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Subject not allowed for this teacher");
        }
    }

    private Set<Long> resolveAllowedSubjectIds(Long teacherId) {
        if (teacherId == null) {
            return Set.of();
        }
        String specialization = jdbcTemplate.query(
                "SELECT specialization FROM teachers WHERE user_id = ?",
                rs -> rs.next() ? rs.getString("specialization") : null,
                teacherId
        );
        if (specialization == null || specialization.isBlank()) {
            return Set.of();
        }
        String normalized = specialization.toLowerCase();
        List<SubjectRow> subjects = jdbcTemplate.query(
                "SELECT id, name FROM subjects",
                (rs, rowNum) -> new SubjectRow(rs.getLong("id"), rs.getString("name"))
        );
        Set<Long> allowed = new LinkedHashSet<>();
        for (SubjectRow row : subjects) {
            if (row.name() == null || row.name().isBlank()) {
                continue;
            }
            String subjectName = row.name().toLowerCase();
            if (normalized.contains(subjectName)) {
                allowed.add(row.id());
            }
        }
        return allowed;
    }

    private SubjectFilter buildSubjectFilter(String alias, Long teacherId) {
        Set<Long> allowedSubjectIds = resolveAllowedSubjectIds(teacherId);
        if (allowedSubjectIds.isEmpty()) {
            return new SubjectFilter("", new Object[]{teacherId}, allowedSubjectIds);
        }
        String inClause = buildInClause(alias + ".subject_id", allowedSubjectIds);
        Object[] params = buildParams(teacherId, allowedSubjectIds);
        return new SubjectFilter(inClause, params, allowedSubjectIds);
    }

    private String buildInClause(String column, Set<Long> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        String placeholders = values.stream().map(v -> "?").collect(Collectors.joining(","));
        return " AND " + column + " IN (" + placeholders + ") ";
    }

    private Object[] buildParams(Long teacherId, Set<Long> values) {
        List<Object> params = new ArrayList<>();
        params.add(teacherId);
        if (values != null && !values.isEmpty()) {
            params.addAll(values);
        }
        return params.toArray();
    }

    private record SubjectRow(Long id, String name) {
    }

    private record SubjectFilter(String whereClause, Object[] params, Set<Long> allowedSubjectIds) {
    }
}
 
