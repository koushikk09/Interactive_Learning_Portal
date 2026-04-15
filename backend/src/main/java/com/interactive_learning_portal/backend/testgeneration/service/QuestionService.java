/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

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
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.IntStream;
import java.util.stream.Collectors;
 
import org.springframework.dao.DataAccessException;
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
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionPageResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.TeacherQuestionGroupView;
import com.interactive_learning_portal.backend.testgeneration.dto.TeacherQuestionView;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.enums.ContentFormat;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamSubjectRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.util.ContentFormatUtil;
 
@Service
public class QuestionService {
 
    private final QuestionRepository questionRepository;
    private final CatalogService catalogService;
    private final JdbcTemplate jdbcTemplate;
    private final TeacherRepository teacherRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final ConcurrentMap<Long, String> courseNameCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, String> examNameCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, String> subjectNameCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, String> topicNameCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, String> chapterNameCache = new ConcurrentHashMap<>();
 
    public QuestionService(QuestionRepository questionRepository,
                           CatalogService catalogService,
                           JdbcTemplate jdbcTemplate,
                           TeacherRepository teacherRepository,
                           ExamSubjectRepository examSubjectRepository) {
        this.questionRepository = questionRepository;
        this.catalogService = catalogService;
        this.jdbcTemplate = jdbcTemplate;
        this.teacherRepository = teacherRepository;
        this.examSubjectRepository = examSubjectRepository;
    }

    public CatalogService getCatalogService() {
        return catalogService;
    }
 
    // Purpose: Handles the saveQuestion operation for this feature.
    // Inputs: Question question
    // Output: Question
    public Question saveQuestion(Question question) {
        applyDefaults(question);
        validateQuestionCatalog(question);
        attachExamSubjectMapping(question);
        attachQuestionToOptions(question);
        Question saved = questionRepository.save(question);
        enrichNames(saved);
        return saved;
    }
 
    @Transactional
    // Purpose: Handles the saveQuestions operation for this feature.
    // Inputs: List<Question> questions
    // Output: List<Question>
    public List<Question> saveQuestions(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questions list cannot be empty");
        }
        questions.forEach(this::applyDefaults);
        questions.forEach(this::validateQuestionCatalog);
        questions.forEach(this::attachExamSubjectMapping);
        questions.forEach(this::attachQuestionToOptions);
        List<Question> saved = questionRepository.saveAll(questions);
        saved.forEach(this::enrichNames);
        return saved;
    }
 
    // Purpose: Handles the getAllQuestions operation for this feature.
    // Inputs: None
    // Output: List<Question>
    public List<Question> getAllQuestions() {
        List<Question> questions = questionRepository.findAll();
        questions.forEach(this::enrichNames);
        return questions;
    }
 
    // Purpose: Handles the getAllTeacherQuestions operation for this feature.
    // Inputs: None
    // Output: List<TeacherQuestionView>
    public List<TeacherQuestionView> getAllTeacherQuestions() {
        List<Question> questions = getAllQuestions();
        return toTeacherViews(questions);
    }

    // Purpose: Handles the getAllTeacherQuestions operation for this feature.
    // Inputs: Long teacherId
    // Output: List<TeacherQuestionView>
    public List<TeacherQuestionView> getAllTeacherQuestions(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        return getAllTeacherQuestions();
    }

    // Purpose: Handles the getTeacherQuestionsGroupedBySubject operation for this feature.
    // Inputs: Long teacherId
    // Output: List<TeacherQuestionGroupView>
    public List<TeacherQuestionGroupView> getTeacherQuestionsGroupedBySubject(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        List<Question> questions = getAllQuestions();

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

            List<TeacherQuestionView> views = subjectQuestions.stream()
                    .map(q -> toTeacherView(q, true))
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

    // Purpose: Handles the getQuestionBankSummary operation for this feature.
    // Inputs: Long teacherId
    // Output: QuestionBankSummaryResponse
    public QuestionBankSummaryResponse getQuestionBankSummary(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }

        QuestionBankSummaryResponse response = new QuestionBankSummaryResponse();
        Long totalQuestions = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM questions",
                Long.class
        );
        Long questionBanks = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM (" +
                        "SELECT DISTINCT COALESCE(esm.subject_id, q.subject_id) AS subject_id, q.topic_id, q.chapter_id " +
                        "FROM questions q " +
                        "LEFT JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id " +
                        "WHERE COALESCE(esm.subject_id, q.subject_id) IS NOT NULL " +
                        "AND q.topic_id IS NOT NULL AND q.chapter_id IS NOT NULL" +
                        ") q",
                Long.class
        );
        Long subjects = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT COALESCE(esm.subject_id, q.subject_id)) " +
                        "FROM questions q " +
                        "LEFT JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id " +
                        "WHERE COALESCE(esm.subject_id, q.subject_id) IS NOT NULL",
                Long.class
        );
        response.setTotalQuestions(totalQuestions == null ? 0L : totalQuestions);
        response.setQuestionBanks(questionBanks == null ? 0L : questionBanks);
        response.setSubjects(subjects == null ? 0L : subjects);
        response.setBanks(Collections.emptyList());
        return response;
    }

    // Purpose: Handles the getTeacherQuestionBanks operation for this feature.
    // Inputs: Long teacherId
    // Output: List<QuestionBankCardView>
    public List<QuestionBankCardView> getTeacherQuestionBanks(Long teacherId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        
        // Fetch teacher's assigned subjects
        Teacher teacher = teacherRepository.findByUserIdWithSubjects(teacherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher profile not found"));
        
        if (teacher.getSubjects() == null || teacher.getSubjects().isEmpty()) {
            return Collections.emptyList();
        }
        
        Set<Long> assignedSubjectIds = teacher.getSubjects().stream()
                .map(Subject::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        
        return fetchQuestionBankCardsForTeacher(assignedSubjectIds);
    }

    // Purpose: Handles the getTeacherQuestionById operation for this feature.
    // Inputs: Long teacherId, Long questionId
    // Output: TeacherQuestionView
    public TeacherQuestionView getTeacherQuestionById(Long teacherId, Long questionId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (questionId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionId is required");
        }
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        enrichNames(question);
        return toTeacherView(question, true);
    }

    // Purpose: Handles the getTeacherQuestionOptionsById operation for this feature.
    // Inputs: Long teacherId, Long questionId
    // Output: List<QuestionOptionResponse>
    public List<QuestionOptionResponse> getTeacherQuestionOptionsById(Long teacherId, Long questionId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (questionId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionId is required");
        }
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        List<QuestionOption> options = question.getOptions();
        if (options == null || options.isEmpty()) {
            return Collections.emptyList();
        }
        return options.stream()
                .map(this::toOptionResponse)
                .collect(Collectors.toList());
    }
    // Purpose: Handles the saveQuestionFromRequest operation for this feature.
    // Inputs: CreateQuestionRequest request
    // Output: Question
    public Question saveQuestionFromRequest(CreateQuestionRequest request) {
        Question question = buildQuestionFromRequest(request);
        return saveQuestion(question);
    }

    @Transactional
    // Purpose: Handles the saveQuestionsFromRequests operation for this feature.
    // Inputs: List<CreateQuestionRequest> requests
    // Output: List<Question>
    public List<Question> saveQuestionsFromRequests(List<CreateQuestionRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questions list cannot be empty");
        }
        List<Question> questions = requests.stream()
                .map(this::buildQuestionFromRequest)
                .collect(Collectors.toList());
        return saveQuestions(questions);
    }

    // Purpose: Handles the toCreateQuestionResponse operation for this feature.
    // Inputs: Question question, CreateQuestionRequest request
    // Output: CreateQuestionResponse
    public CreateQuestionResponse toCreateQuestionResponse(Question question, CreateQuestionRequest request) {
        CreateQuestionResponse response = new CreateQuestionResponse();
        response.setQuestionId(question == null ? null : question.getId());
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
        response.setNumericalMin(null);
        response.setNumericalMax(null);
        response.setHint(question.getHint());
        response.setStatus(request == null ? null : request.getStatus());
        response.setSolution(null);
        response.setOptions(
                question.getOptions() == null ? Collections.emptyList() : question.getOptions().stream()
                        .map(this::toOptionResponse)
                        .collect(Collectors.toList())
        );
        return response;
    }
 
    // Purpose: Handles the getQuestionsBySubjectAndTopic operation for this feature.
    // Inputs: Long subjectId, Long topicId
    // Output: List<Question>
    public List<Question> getQuestionsBySubjectAndTopic(Long subjectId, Long topicId) {
        catalogService.validateSubjectAndTopic(subjectId, topicId);
        List<Question> questions = questionRepository.findByExamSubjectMapping_Subject_IdAndTopicId(subjectId, topicId);
        questions.forEach(this::enrichNames);
        return questions;
    }
 
    // Purpose: Handles the getQuestionsBySubjectTopicAndChapter operation for this feature.
    // Inputs: Long subjectId, Long topicId, Long chapterId
    // Output: List<Question>
    public List<Question> getQuestionsBySubjectTopicAndChapter(Long subjectId,
                                                               Long topicId,
                                                               Long chapterId) {
        catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        List<Question> questions =
                questionRepository.findByExamSubjectMapping_Subject_IdAndTopicIdAndChapterId(subjectId, topicId, Math.toIntExact(chapterId));
        questions.forEach(this::enrichNames);
        return questions;
    }
 
    // Purpose: Handles the getTeacherQuestionsBySubjectAndTopic operation for this feature.
    // Inputs: Long subjectId, Long topicId
    // Output: List<TeacherQuestionView>
    public List<TeacherQuestionView> getTeacherQuestionsBySubjectAndTopic(Long subjectId, Long topicId) {
        return toTeacherViews(getQuestionsBySubjectAndTopic(subjectId, topicId));
    }
 
    // Purpose: Handles the getTeacherQuestionsBySubjectTopicAndChapter operation for this feature.
    // Inputs: Long subjectId, Long topicId, Long chapterId
    // Output: List<TeacherQuestionView>
    public List<TeacherQuestionView> getTeacherQuestionsBySubjectTopicAndChapter(Long subjectId,
                                                                                 Long topicId,
                                                                                 Long chapterId) {
        return toTeacherViews(getQuestionsBySubjectTopicAndChapter(subjectId, topicId, chapterId));
    }

    // Purpose: Handles the getTeacherQuestionsBySubjectAndTopic operation for this feature.
    // Inputs: Long teacherId, Long subjectId, Long topicId
    // Output: List<TeacherQuestionView>
    public List<TeacherQuestionView> getTeacherQuestionsBySubjectAndTopic(Long teacherId,
                                                                          Long subjectId,
                                                                          Long topicId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        catalogService.validateSubjectAndTopic(subjectId, topicId);
        return toTeacherViews(getQuestionsBySubjectAndTopic(subjectId, topicId));
    }

    // Purpose: Handles the getTeacherQuestionsBySubjectTopicAndChapter operation for this feature.
    // Inputs: Long teacherId, Long subjectId, Long topicId, Long chapterId
    // Output: List<TeacherQuestionView>
    public List<TeacherQuestionView> getTeacherQuestionsBySubjectTopicAndChapter(Long teacherId,
                                                                                 Long subjectId,
                                                                                 Long topicId,
                                                                                 Long chapterId) {
        return getTeacherQuestionsBySubjectTopicAndChapter(teacherId, subjectId, topicId, chapterId, true);
    }

    // Purpose: Handles the getTeacherQuestionsBySubjectTopicAndChapter operation for this feature.
    // Inputs: Long teacherId, Long subjectId, Long topicId, Long chapterId, boolean includeOptions
    // Output: List<TeacherQuestionView>
    public List<TeacherQuestionView> getTeacherQuestionsBySubjectTopicAndChapter(Long teacherId,
                                                                                 Long subjectId,
                                                                                 Long topicId,
                                                                                 Long chapterId,
                                                                                 boolean includeOptions) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        return toTeacherViews(
                getQuestionsBySubjectTopicAndChapter(subjectId, topicId, chapterId),
                includeOptions
        );
    }

    // Purpose: Handles the getTeacherQuestionsBySubjectTopicAndChapterPaged operation for this feature.
    // Inputs: Long teacherId, Long subjectId, Long topicId, Long chapterId, boolean includeOptions, int page, int size
    // Output: QuestionPageResponse
    public QuestionPageResponse getTeacherQuestionsBySubjectTopicAndChapterPaged(Long teacherId,
                                                                                 Long subjectId,
                                                                                 Long topicId,
                                                                                 Long chapterId,
                                                                                 boolean includeOptions,
                                                                                 int page,
                                                                                 int size) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        page,
                        size,
                        org.springframework.data.domain.Sort.by("id").ascending()
                );
        org.springframework.data.domain.Page<Question> result =
                questionRepository.findByExamSubjectMapping_Subject_IdAndTopicIdAndChapterId(
                        subjectId,
                        topicId,
                        Math.toIntExact(chapterId),
                        pageable
                );
        List<Question> questions = result.getContent();
        questions.forEach(this::enrichNames);

        QuestionPageResponse response = new QuestionPageResponse();
        response.setItems(toTeacherViews(questions, includeOptions));
        response.setPage(result.getNumber());
        response.setSize(result.getSize());
        response.setTotalElements(result.getTotalElements());
        response.setTotalPages(result.getTotalPages());
        return response;
    }

    // Purpose: Handles the updateQuestionById operation for this feature.
    // Inputs: Long teacherId, Long questionId, CreateQuestionRequest request
    // Output: Question
    @Transactional
    public Question updateQuestionById(Long teacherId, Long questionId, CreateQuestionRequest request) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (questionId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionId is required");
        }
        Question existing = resolveTeacherQuestionById(teacherId, questionId);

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
        if (request.getQuestionType() == com.interactive_learning_portal.backend.testgeneration.enums.QuestionType.NUMERICAL) {
            existing.setNumericalMin(request.getNumericalMin());
            existing.setNumericalMax(request.getNumericalMax());
        } else {
            existing.setNumericalMin(null);
            existing.setNumericalMax(null);
        }
        existing.setHint(request.getHint());
        existing.setStatus(request.getStatus());
        replaceOptions(existing, toOptionEntities(request.getOptions()));

        return saveQuestion(existing);
    }
 
    // Purpose: Handles the deleteQuestionById operation for this feature.
    // Inputs: Long teacherId, Long questionId
    // Output: void
    @Transactional
    public void deleteQuestionById(Long teacherId, Long questionId) {
        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (questionId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionId is required");
        }
        deleteQuestionWithDependencies(questionId);
    }

    // Purpose: Handles the getTeacherQuestionsPaged operation for this feature.
    // Inputs: boolean includeOptions, int page, int size
    // Output: QuestionPageResponse
    public QuestionPageResponse getAllTeacherQuestionsPaged(boolean includeOptions, int page, int size) {
        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        page,
                        size,
                        org.springframework.data.domain.Sort.by("id").ascending()
                );
        org.springframework.data.domain.Page<Question> result = questionRepository.findAll(pageable);
        List<Question> questions = result.getContent();
        questions.forEach(this::enrichNames);

        QuestionPageResponse response = new QuestionPageResponse();
        response.setItems(toTeacherViews(questions, includeOptions));
        response.setPage(result.getNumber());
        response.setSize(result.getSize());
        response.setTotalElements(result.getTotalElements());
        response.setTotalPages(result.getTotalPages());
        return response;
    }
 
    // Purpose: Handles the attachQuestionToOptions operation for this feature.
    // Inputs: Question question
    // Output: void
    private void attachQuestionToOptions(Question question) {
        if (question.getOptions() == null) {
            return;
        }
        for (QuestionOption option : question.getOptions()) {
            option.setQuestion(question);
        }
    }
 
    // Purpose: Handles the validateQuestionCatalog operation for this feature.
    // Inputs: Question question
    // Output: void
    private void validateQuestionCatalog(Question question) {
        if (question == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
        }
        if (question.getSubjectId() == null || question.getTopicId() == null || question.getChapterId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId, topicId and chapterId are required");
        }
        catalogService.validateSubjectTopicAndChapter(
                question.getSubjectId().longValue(),
                question.getTopicId().longValue(),
                question.getChapterId().longValue()
        );
    }
 
    // Purpose: Handles the applyDefaults operation for this feature.
    // Inputs: Question question
    // Output: void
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
 
    // Purpose: Handles the enrichNames operation for this feature.
    // Inputs: Question question
    // Output: void
    private void enrichNames(Question question) {
        if (question == null) {
            return;
        }
        if (question.getCourseId() != null) {
            question.setCourseName(resolveCachedName(
                    courseNameCache,
                    question.getCourseId().longValue(),
                    "SELECT title FROM courses WHERE id = ?"
            ));
        }
        if (question.getExamId() != null) {
            question.setExamName(resolveCachedName(
                    examNameCache,
                    question.getExamId().longValue(),
                    "SELECT name FROM exams WHERE id = ?"
            ));
        }
        if (question.getSubjectId() != null) {
            question.setSubjectName(resolveCachedName(
                    subjectNameCache,
                    question.getSubjectId().longValue(),
                    "SELECT subject_name FROM subject WHERE subject_id = ?"
            ));
        }
        if (question.getTopicId() != null) {
            question.setTopicName(resolveCachedName(
                    topicNameCache,
                    question.getTopicId().longValue(),
                    "SELECT name FROM topics WHERE id = ?"
            ));
        }
        if (question.getChapterId() != null) {
            question.setChapterName(resolveCachedName(
                    chapterNameCache,
                    question.getChapterId().longValue(),
                    "SELECT name FROM chapters WHERE id = ?"
            ));
        }
    }

    // Purpose: Handles the resolveCachedName operation for this feature.
    // Inputs: ConcurrentMap<Long, String> cache, Long id, String sql
    // Output: String
    private String resolveCachedName(ConcurrentMap<Long, String> cache, Long id, String sql) {
        if (id == null) {
            return null;
        }
        return cache.computeIfAbsent(id, key -> jdbcTemplate.query(
                sql,
                rs -> rs.next() ? rs.getString(1) : null,
                key
        ));
    }
 
    // Purpose: Handles the validateCreateQuestionRequest operation for this feature.
    // Inputs: CreateQuestionRequest request
    // Output: void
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

        if (request.getQuestionType() == com.interactive_learning_portal.backend.testgeneration.enums.QuestionType.NUMERICAL) {
            if (request.getNumericalMin() == null || request.getNumericalMax() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "numericalMin and numericalMax are required for NUMERICAL questions"
                );
            }
            if (request.getNumericalMin() > request.getNumericalMax()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "numericalMin must be <= numericalMax"
                );
            }
        }
    }
 
    // Purpose: Handles the resolveCatalogIds operation for this feature.
    // Inputs: CreateQuestionRequest request
    // Output: CatalogIds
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

    // Purpose: Handles the buildQuestionFromRequest operation for this feature.
    // Inputs: CreateQuestionRequest request
    // Output: Question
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
        if (request.getQuestionType() == com.interactive_learning_portal.backend.testgeneration.enums.QuestionType.NUMERICAL) {
            question.setNumericalMin(request.getNumericalMin());
            question.setNumericalMax(request.getNumericalMax());
        } else {
            question.setNumericalMin(null);
            question.setNumericalMax(null);
        }
        question.setHint(request.getHint());
        question.setStatus(request.getStatus());
        question.setOptions(toOptionEntities(request.getOptions()));

        return question;
    }

    // Purpose: Handles the resolveCourseId operation for this feature.
    // Inputs: String courseName, Long subjectId
    // Output: Long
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
 
    // Purpose: Handles the resolveExamId operation for this feature.
    // Inputs: Integer subjectId
    // Output: Integer
    private Integer resolveExamId(Integer subjectId) {
        if (subjectId != null) {
            try {
            List<Integer> examIds = jdbcTemplate.query(
                    "SELECT exam_id FROM exam_subject_mapping WHERE subject_id = ? ORDER BY id LIMIT 1",
                    (rs, rowNum) -> rs.getInt("exam_id"),
                    subjectId
            );
            if (!examIds.isEmpty()) {
                return examIds.get(0);
            }
            } catch (Exception ignored) {
                // Fall through to the lightweight fallback below.
            }
        }
        try {
            Integer fallbackExamId = jdbcTemplate.query(
                    "SELECT id FROM exams ORDER BY id LIMIT 1",
                    rs -> rs.next() ? rs.getInt("id") : null
            );
            if (fallbackExamId != null) {
                return fallbackExamId;
            }
        } catch (Exception ignored) {
            // No exam master table in this database. Use a nullable exam reference.
        }
        return null;
    }

    // Purpose: Handles the resolveExamIdByName operation for this feature.
    // Inputs: String examName
    // Output: Integer
    private Integer resolveExamIdByName(String examName) {
        if (isBlank(examName)) {
            return null;
        }
        try {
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
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }

    // Purpose: Handles the normalizeExamToken operation for this feature.
    // Inputs: String value
    // Output: String
    private String normalizeExamToken(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    // Purpose: Handles the toOptionEntities operation for this feature.
    // Inputs: List<QuestionOptionRequest> options
    // Output: List<QuestionOption>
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

    // Purpose: Handles the replaceOptions operation for this feature.
    // Inputs: Question question, List<QuestionOption> newOptions
    // Output: void
    private void replaceOptions(Question question, List<QuestionOption> newOptions) {
        List<QuestionOption> current = question.getOptions();
        if (current == null) {
            question.setOptions(new ArrayList<>());
            current = question.getOptions();
        }

        if (newOptions == null || newOptions.isEmpty()) {
            attachQuestionToOptions(question);
            return;
        }

        int existingCount = current.size();
        for (int i = 0; i < newOptions.size(); i++) {
            QuestionOption incoming = newOptions.get(i);
            if (i < existingCount) {
                QuestionOption existing = current.get(i);
                existing.setOptionText(incoming.getOptionText());
                existing.setOptionImageUrl(incoming.getOptionImageUrl());
                existing.setCorrect(incoming.isCorrect());
            } else {
                incoming.setQuestion(question);
                current.add(incoming);
            }
        }

        attachQuestionToOptions(question);
    }

    // Purpose: Handles the deleteQuestionWithDependencies operation for this feature.
    // Inputs: Question question
    // Output: void
    private void deleteQuestionWithDependencies(Long questionId) {
        if (questionId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found");
        }

        jdbcTemplate.update("DELETE FROM test_answers WHERE question_id = ?", questionId);
        jdbcTemplate.update("DELETE FROM test_questions WHERE question_id = ?", questionId);
        jdbcTemplate.update("DELETE FROM options WHERE question_id = ?", questionId);
        int deletedQuestions = jdbcTemplate.update("DELETE FROM questions WHERE id = ?", questionId);
        if (deletedQuestions == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found");
        }
    }

    // Purpose: Handles the nullOutSelectedOptionReferences operation for this feature.
    // Inputs: Long questionId
    // Output: void
    private void nullOutSelectedOptionReferences(Long questionId) {
        List<Long> optionIds = jdbcTemplate.query(
                "SELECT id FROM options WHERE question_id = ?",
                (rs, rowNum) -> rs.getLong("id"),
                questionId
        );
        if (optionIds.isEmpty()) {
            return;
        }

        String placeholders = optionIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(", "));
        String sql = "UPDATE test_answers SET selected_option_id = NULL " +
                "WHERE selected_option_id IN (" + placeholders + ")";
        jdbcTemplate.update(sql, optionIds.toArray());
    }

    // Purpose: Handles the toOptionResponse operation for this feature.
    // Inputs: QuestionOption option
    // Output: QuestionOptionResponse
    private QuestionOptionResponse toOptionResponse(QuestionOption option) {
        QuestionOptionResponse response = new QuestionOptionResponse();
        response.setId(option.getId());
        response.setOptionText(option.getOptionText());
        response.setOptionImageUrl(normalizeFileUrl(option.getOptionImageUrl()));
        response.setCorrect(option.isCorrect());
        return response;
    }
 
    // Purpose: Handles the toTeacherViews operation for this feature.
    // Inputs: List<Question> questions
    // Output: List<TeacherQuestionView>
    private List<TeacherQuestionView> toTeacherViews(List<Question> questions) {
        return toTeacherViews(questions, true);
    }

    // Purpose: Handles the toTeacherViews operation for this feature.
    // Inputs: List<Question> questions, boolean includeOptions
    // Output: List<TeacherQuestionView>
    private List<TeacherQuestionView> toTeacherViews(List<Question> questions, boolean includeOptions) {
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
 
        return ordered.stream()
                .map(q -> toTeacherView(q, includeOptions))
                .collect(Collectors.toList());
    }
 
    // Purpose: Handles the toTeacherView operation for this feature.
    // Inputs: Question question, boolean includeOptions
    // Output: TeacherQuestionView
    private TeacherQuestionView toTeacherView(Question question, boolean includeOptions) {
        TeacherQuestionView view = new TeacherQuestionView();
        view.setQuestionId(question == null ? null : question.getId());
        view.setCreatedBy(question == null ? null : question.getCreatedBy());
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
        view.setNumericalMin(question.getNumericalMin());
        view.setNumericalMax(question.getNumericalMax());
        view.setDifficulty(question.getDifficulty());
        view.setQuestionType(question.getQuestionType());
        view.setHint(question.getHint());
        view.setStatus(question.getStatus());
        if (includeOptions) {
            view.setOptions(
                    question.getOptions() == null ? Collections.emptyList() : question.getOptions().stream()
                            .map(this::toOptionResponse)
                            .collect(Collectors.toList())
            );
        } else {
            view.setOptions(Collections.emptyList());
        }
        return view;
    }
 
    // Purpose: Handles the resolveTeacherQuestionById operation for this feature.
    // Inputs: Long teacherId, Long questionId
    // Output: Question
    private Question resolveTeacherQuestionById(Long teacherId, Long questionId) {
        return questionRepository.findByIdAndCreatedBy(questionId, teacherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
    }

    // Purpose: Handles the resolveAccessibleQuestionById operation for this feature.
    // Inputs: Long teacherId, Long questionId
    // Output: Question
    private Question resolveAccessibleQuestionById(Long teacherId, Long questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
    }

    // Purpose: Resolves and attaches the exam-subject mapping for a question.
    // Inputs: Question question
    // Output: void
    private void attachExamSubjectMapping(Question question) {
        if (question == null) {
            return;
        }
        if (question.getExamId() == null || question.getSubjectId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "examId and subjectId are required to resolve exam_subject_mapping_id"
            );
        }
        ExamSubjects mapping = examSubjectRepository
                .findByExamIdAndSubjectId(question.getExamId().longValue(), question.getSubjectId().longValue())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No exam-subject mapping found for the selected exam and subject"
                ));
        question.setExamSubjectMapping(mapping);
    }

    // Purpose: Handles the isBlank operation for this feature.
    // Inputs: String value
    // Output: boolean
    private boolean isBlank(String value) {
        return Optional.ofNullable(value).map(String::trim).orElse("").isEmpty();
    }
 
 
    // Purpose: Handles the parseContentFormat operation for this feature.
    // Inputs: String value
    // Output: ContentFormat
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

    // Purpose: Handles the normalizeFileUrl operation for this feature.
    // Inputs: String value
    // Output: String
    private String normalizeFileUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("http://")
                || trimmed.startsWith("https://")
                || trimmed.startsWith("data:")
                || trimmed.startsWith("blob:")) {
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
 
    // Purpose: Handles the getCourseId operation for this feature.
    // Inputs: None
    // Output: Long
        public Long getCourseId() {
            return courseId;
        }
 
    // Purpose: Handles the getSubjectId operation for this feature.
    // Inputs: None
    // Output: Long
        public Long getSubjectId() {
            return subjectId;
        }
 
    // Purpose: Handles the getTopicId operation for this feature.
    // Inputs: None
    // Output: Long
        public Long getTopicId() {
            return topicId;
        }
 
    // Purpose: Handles the getChapterId operation for this feature.
    // Inputs: None
    // Output: Long
        public Long getChapterId() {
            return chapterId;
        }
    }

    // Purpose: Handles the fetchQuestionBankCards operation for this feature.
    // Inputs: Long teacherId, Set<Long> allowedSubjectIds
    // Output: List<QuestionBankCardView>
    private List<QuestionBankCardView> fetchQuestionBankCards(List<Question> questions) {
        Map<GroupKey, Map<String, Long>> difficultyCounts = fetchDifficultyCounts(null);

        List<QuestionBankCardView> result = jdbcTemplate.query(
                "SELECT COALESCE(esm.subject_id, q.subject_id) AS subject_id, " +
                        "s.subject_name AS subject_name, " +
                        "q.topic_id, " +
                        "t.name AS topic_name, " +
                        "q.chapter_id, " +
                        "c.name AS chapter_name, " +
                        "COUNT(*) AS question_count " +
                        "FROM questions q " +
                        "LEFT JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id " +
                        "LEFT JOIN subject s ON s.subject_id = COALESCE(esm.subject_id, q.subject_id) " +
                        "LEFT JOIN topics t ON t.id = q.topic_id " +
                        "LEFT JOIN chapters c ON c.id = q.chapter_id " +
                        "WHERE COALESCE(esm.subject_id, q.subject_id) IS NOT NULL " +
                        "AND q.topic_id IS NOT NULL " +
                        "AND q.chapter_id IS NOT NULL " +
                        "GROUP BY COALESCE(esm.subject_id, q.subject_id), s.subject_name, q.topic_id, t.name, q.chapter_id, c.name " +
                        "ORDER BY COUNT(*) DESC, q.chapter_id ASC",
                (rs, rowNum) -> {
                    QuestionBankCardView view = new QuestionBankCardView();
                    long subjectId = rs.getLong("subject_id");
                    long topicId = rs.getLong("topic_id");
                    long chapterId = rs.getLong("chapter_id");
                    view.setSubjectId(subjectId);
                    view.setSubjectName(rs.getString("subject_name"));
                    view.setTopicId(topicId);
                    view.setTopicName(rs.getString("topic_name"));
                    view.setChapterId(chapterId);
                    view.setChapterName(rs.getString("chapter_name"));
                    view.setQuestionCount(rs.getLong("question_count"));
                    view.setLastUpdated(null);
                    view.setDifficulty(null);
                    return view;
                }
        );

        result.forEach(view -> view.setDifficulty(resolveDominantDifficulty(difficultyCounts, view)));
        result.sort(Comparator
                .comparing(QuestionBankCardView::getQuestionCount, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(QuestionBankCardView::getChapterId, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    // Purpose: Handles the fetchQuestionBankCardsForTeacher operation for this feature.
    // Inputs: Set<Long> assignedSubjectIds
    // Output: List<QuestionBankCardView>
    private List<QuestionBankCardView> fetchQuestionBankCardsForTeacher(Set<Long> assignedSubjectIds) {
        if (assignedSubjectIds == null || assignedSubjectIds.isEmpty()) {
            return Collections.emptyList();
        }

        Map<GroupKey, Map<String, Long>> difficultyCounts = fetchDifficultyCounts(null);

        String placeholders = assignedSubjectIds.stream().map(id -> "?").collect(Collectors.joining(","));

        List<QuestionBankCardView> result = jdbcTemplate.query(
                "SELECT COALESCE(esm.subject_id, q.subject_id) AS subject_id, " +
                        "s.subject_name AS subject_name, " +
                        "q.topic_id, " +
                        "t.name AS topic_name, " +
                        "q.chapter_id, " +
                        "c.name AS chapter_name, " +
                        "COUNT(*) AS question_count " +
                        "FROM questions q " +
                        "LEFT JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id " +
                        "LEFT JOIN subject s ON s.subject_id = COALESCE(esm.subject_id, q.subject_id) " +
                        "LEFT JOIN topics t ON t.id = q.topic_id " +
                        "LEFT JOIN chapters c ON c.id = q.chapter_id " +
                        "WHERE COALESCE(esm.subject_id, q.subject_id) IN (" + placeholders + ") " +
                        "AND q.topic_id IS NOT NULL " +
                        "AND q.chapter_id IS NOT NULL " +
                        "GROUP BY COALESCE(esm.subject_id, q.subject_id), s.subject_name, q.topic_id, t.name, q.chapter_id, c.name " +
                        "ORDER BY COUNT(*) DESC, q.chapter_id ASC",
                assignedSubjectIds.toArray(),
                (rs, rowNum) -> {
                    QuestionBankCardView view = new QuestionBankCardView();
                    long subjectId = rs.getLong("subject_id");
                    long topicId = rs.getLong("topic_id");
                    long chapterId = rs.getLong("chapter_id");
                    view.setSubjectId(subjectId);
                    view.setSubjectName(rs.getString("subject_name"));
                    view.setTopicId(topicId);
                    view.setTopicName(rs.getString("topic_name"));
                    view.setChapterId(chapterId);
                    view.setChapterName(rs.getString("chapter_name"));
                    view.setQuestionCount(rs.getLong("question_count"));
                    view.setLastUpdated(null);
                    view.setDifficulty(null);
                    return view;
                }
        );

        result.forEach(view -> view.setDifficulty(resolveDominantDifficulty(difficultyCounts, view)));
        result.sort(Comparator
                .comparing(QuestionBankCardView::getQuestionCount, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(QuestionBankCardView::getChapterId, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    // Purpose: Handles the fetchDifficultyCounts operation for this feature.
    // Inputs: List<Question> questions
    // Output: Map<GroupKey, Map<String, Long>>
    private Map<GroupKey, Map<String, Long>> fetchDifficultyCounts(List<Question> questions) {
        Map<GroupKey, Map<String, Long>> result = new HashMap<>();
        jdbcTemplate.query(
                "SELECT COALESCE(esm.subject_id, q.subject_id) AS subject_id, " +
                        "q.topic_id, " +
                        "q.chapter_id, " +
                        "q.difficulty, " +
                        "COUNT(*) AS question_count " +
                        "FROM questions q " +
                        "LEFT JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id " +
                        "WHERE COALESCE(esm.subject_id, q.subject_id) IS NOT NULL " +
                        "AND q.topic_id IS NOT NULL " +
                        "AND q.chapter_id IS NOT NULL " +
                        "GROUP BY COALESCE(esm.subject_id, q.subject_id), q.topic_id, q.chapter_id, q.difficulty",
                rs -> {
                    Long subjectId = rs.getLong("subject_id");
                    Long topicId = rs.getLong("topic_id");
                    Long chapterId = rs.getLong("chapter_id");
                    String difficulty = rs.getString("difficulty");
                    Long count = rs.getLong("question_count");

                    if (difficulty != null && !difficulty.isBlank()) {
                        GroupKey key = new GroupKey(subjectId, topicId, chapterId);
                        result.computeIfAbsent(key, k -> new HashMap<>())
                                .merge(difficulty, count, Long::sum);
                    }
                }
        );
        return result;
    }

    // Purpose: Handles the resolveDominantDifficulty operation for this feature.
    // Inputs: Map<GroupKey, Map<String, Long> counts, QuestionBankCardView view
    // Output: String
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

    // Purpose: Handles the formatLastUpdated operation for this feature.
    // Inputs: Object value
    // Output: String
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
    // Purpose: Handles the equals operation for this feature.
    // Inputs: Object obj
    // Output: boolean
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
    // Purpose: Handles the hashCode operation for this feature.
    // Inputs: None
    // Output: int
        public int hashCode() {
            int result = subjectId.hashCode();
            result = 31 * result + topicId.hashCode();
            result = 31 * result + chapterId.hashCode();
            return result;
        }
    }

    // Purpose: Handles the validateSubjectAllowed operation for this feature.
    // Inputs: Long teacherId, Long subjectId
    // Output: void
    private void validateSubjectAllowed(Long teacherId, Long subjectId) {
        // Subject restrictions are intentionally disabled for teacher question access.
    }

    // Purpose: Handles the resolveAllowedSubjectIds operation for this feature.
    // Inputs: Long teacherId
    // Output: Set<Long>
    private Set<Long> resolveAllowedSubjectIds(Long teacherId) {
        if (teacherId == null) {
            return Set.of();
        }
        List<Long> subjectIds;
        try {
            subjectIds = jdbcTemplate.query(
                    "SELECT ts.subject_id " +
                            "FROM teacher_subjects ts " +
                            "JOIN teachers t ON t.id = ts.teacher_id " +
                            "WHERE t.user_id = ?",
                    (rs, rowNum) -> rs.getLong("subject_id"),
                    teacherId
            );
        } catch (DataAccessException ex) {
            return Set.of();
        }
        Set<Long> allowed = new LinkedHashSet<>();
        for (Long subjectId : subjectIds) {
            if (subjectId != null) {
                allowed.add(subjectId);
            }
        }
        return allowed;
    }

    // Purpose: Handles the requireAllowedSubjectIds operation for this feature.
    // Inputs: Long teacherId
    // Output: Set<Long>
    private Set<Long> requireAllowedSubjectIds(Long teacherId) {
        return Set.of();
    }

    // Purpose: Handles the validateTeacherSubjectAccess operation for this feature.
    // Inputs: Long teacherId, Long subjectId
    // Output: void
    private void validateTeacherSubjectAccess(Long teacherId, Long subjectId) {
        // Subject restrictions are intentionally disabled for teacher question management.
    }

    // Purpose: Handles the normalizeSubjectText operation for this feature.
    // Inputs: String value
    // Output: String
    private String normalizeSubjectText(String value) {
        return Optional.ofNullable(value)
                .map(String::trim)
                .map(text -> text.replaceAll("\\s+", " ").toLowerCase())
                .orElse("");
    }

    // Purpose: Handles the buildSubjectFilter operation for this feature.
    // Inputs: String alias, Long teacherId
    // Output: SubjectFilter
    private SubjectFilter buildSubjectFilter(String alias, Long teacherId) {
        Set<Long> allowedSubjectIds = resolveAllowedSubjectIds(teacherId);
        if (allowedSubjectIds.isEmpty()) {
            return new SubjectFilter("", new Object[0], allowedSubjectIds);
        }
        String placeholders = allowedSubjectIds.stream().map(value -> "?").collect(Collectors.joining(","));
        String inClause = " EXISTS (SELECT 1 FROM exam_subject_mapping esm WHERE esm.id = "
                + alias + ".exam_subject_mapping_id AND esm.subject_id IN (" + placeholders + ")) ";
        Object[] params = buildParams(allowedSubjectIds);
        return new SubjectFilter(inClause, params, allowedSubjectIds);
    }

    // Purpose: Handles the buildInClause operation for this feature.
    // Inputs: String column, Set<Long> values
    // Output: String
    private String buildInClause(String column, Set<Long> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        String placeholders = values.stream().map(v -> "?").collect(Collectors.joining(","));
        return " AND " + column + " IN (" + placeholders + ") ";
    }

    // Purpose: Handles the buildParams operation for this feature.
    // Inputs: Long teacherId, Set<Long> values
    // Output: Object[]
    private Object[] buildParams(Long teacherId, Set<Long> values) {
        List<Object> params = new ArrayList<>();
        params.add(teacherId);
        if (values != null && !values.isEmpty()) {
            params.addAll(values);
        }
        return params.toArray();
    }

    // Purpose: Handles the buildParams operation for this feature.
    // Inputs: Set<Long> values
    // Output: Object[]
    private Object[] buildParams(Set<Long> values) {
        List<Object> params = new ArrayList<>();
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
 
