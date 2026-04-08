/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import com.interactive_learning_portal.backend.testgeneration.dto.SmeExamPatternResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.SmeQuestionOptionView;
import com.interactive_learning_portal.backend.testgeneration.dto.SmeQuestionPreviewView;
import com.interactive_learning_portal.backend.testgeneration.dto.SmeQuestionSearchResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionOptionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.util.ContentFormatUtil;
import com.interactive_learning_portal.backend.testgeneration.util.SmeQuestionTypeUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SmeQuestionDiscoveryService {

    private final JdbcTemplate jdbcTemplate;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final SmeExamPatternService patternService;

    public SmeQuestionDiscoveryService(JdbcTemplate jdbcTemplate,
                                       QuestionRepository questionRepository,
                                       QuestionOptionRepository optionRepository,
                                       SmeExamPatternService patternService) {
        this.jdbcTemplate = jdbcTemplate;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.patternService = patternService;
    }

    // Purpose: Handles the searchQuestions operation for this feature.
    // Inputs: String examCode, Long subjectId, Long topicId, Long chapterId, String difficulty, String questionType, Integer page, Integer size, boolean patternOnly
    // Output: SmeQuestionSearchResponse
    public SmeQuestionSearchResponse searchQuestions(String examCode,
                                                     Long subjectId,
                                                     Long topicId,
                                                     Long chapterId,
                                                     String difficulty,
                                                     String questionType,
                                                     Integer page,
                                                     Integer size,
                                                     boolean patternOnly) {
        int safePage = page == null || page < 0 ? 0 : page;
        int safeSize = size == null || size <= 0 ? 20 : Math.min(size, 200);

        Long examId = examCode == null || examCode.isBlank() ? null : patternService.resolveExamIdByCodeLenient(examCode);
        if (examCode != null && !examCode.isBlank() && examId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid examCode: " + examCode);
        }

        List<Long> allowedSubjects = null;
        List<String> allowedQuestionTypes = null;
        if (patternOnly && examCode != null && !examCode.isBlank()) {
            SmeExamPatternResponse pattern = patternService.getPatternByExamCode(examCode);
            allowedSubjects = pattern.getSubjects() == null
                    ? List.of()
                    : pattern.getSubjects().stream()
                    .map(SmeExamPatternResponse.SubjectPattern::getSubjectId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            allowedQuestionTypes = pattern.getSubjects() == null
                    ? List.of()
                    : pattern.getSubjects().stream()
                    .filter(subject -> subject.getSections() != null)
                    .flatMap(subject -> subject.getSections().stream())
                    .map(SmeExamPatternResponse.SectionPattern::getQuestionType)
                    .filter(Objects::nonNull)
                    .map(SmeQuestionTypeUtil::normalizeSmeType)
                    .distinct()
                    .collect(Collectors.toList());
        }

        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");

        if (examId != null) {
            where.append(" AND q.exam_id = ? ");
            params.add(examId);
        }
        if (subjectId != null) {
            where.append(" AND esm.subject_id = ? ");
            params.add(subjectId);
        } else if (allowedSubjects != null && !allowedSubjects.isEmpty()) {
            where.append(" AND esm.subject_id IN (" + placeholders(allowedSubjects.size()) + ") ");
            params.addAll(allowedSubjects);
        }
        if (topicId != null) {
            where.append(" AND q.topic_id = ? ");
            params.add(topicId);
        }
        if (chapterId != null) {
            where.append(" AND q.chapter_id = ? ");
            params.add(chapterId);
        }
        if (difficulty != null && !difficulty.isBlank()) {
            where.append(" AND UPPER(q.difficulty) = UPPER(?) ");
            params.add(difficulty.trim());
        }
        if (questionType != null && !questionType.isBlank()) {
            List<String> mapped = SmeQuestionTypeUtil.toQuestionBankTypes(questionType.trim());
            if (!mapped.isEmpty()) {
                where.append(" AND q.question_type IN (" + placeholders(mapped.size()) + ") ");
                params.addAll(mapped);
            }
        } else if (allowedQuestionTypes != null && !allowedQuestionTypes.isEmpty()) {
            List<String> mapped = allowedQuestionTypes.stream()
                    .flatMap(type -> SmeQuestionTypeUtil.toQuestionBankTypes(type).stream())
                    .distinct()
                    .collect(Collectors.toList());
            if (!mapped.isEmpty()) {
                where.append(" AND q.question_type IN (" + placeholders(mapped.size()) + ") ");
                params.addAll(mapped);
            }
        }

        long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM questions q " +
                        "LEFT JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id" + where,
                params.toArray(),
                Long.class
        );

        params.add(safeSize);
        params.add(safePage * safeSize);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT q.id, q.exam_id, e.name AS exam_name, esm.subject_id, s.name AS subject_name, "
                        + "q.topic_id, t.name AS topic_name, q.chapter_id, c.name AS chapter_name, "
                        + "q.question_text, q.question_type, q.difficulty, q.marks "
                        + "FROM questions q "
                        + "LEFT JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id "
                        + "LEFT JOIN exams e ON e.id = q.exam_id "
                        + "LEFT JOIN subjects s ON s.id = esm.subject_id "
                        + "LEFT JOIN topics t ON t.id = q.topic_id "
                        + "LEFT JOIN chapters c ON c.id = q.chapter_id "
                        + where
                        + " ORDER BY q.id LIMIT ? OFFSET ?",
                params.toArray()
        );

        List<SmeQuestionPreviewView> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            SmeQuestionPreviewView view = new SmeQuestionPreviewView();
            view.setQuestionId(((Number) row.get("id")).longValue());
            view.setExamId(row.get("exam_id") == null ? null : ((Number) row.get("exam_id")).intValue());
            view.setExamName(row.get("exam_name") == null ? null : row.get("exam_name").toString());
            view.setSubjectId(row.get("subject_id") == null ? null : ((Number) row.get("subject_id")).intValue());
            view.setSubjectName(row.get("subject_name") == null ? null : row.get("subject_name").toString());
            view.setTopicId(row.get("topic_id") == null ? null : ((Number) row.get("topic_id")).intValue());
            view.setTopicName(row.get("topic_name") == null ? null : row.get("topic_name").toString());
            view.setChapterId(row.get("chapter_id") == null ? null : ((Number) row.get("chapter_id")).intValue());
            view.setChapterName(row.get("chapter_name") == null ? null : row.get("chapter_name").toString());
            view.setQuestionText(row.get("question_text") == null ? null : row.get("question_text").toString());
            String rawType = row.get("question_type") == null ? null : row.get("question_type").toString();
            view.setQuestionType(SmeQuestionTypeUtil.normalizeSmeType(rawType));
            view.setDifficulty(row.get("difficulty") == null ? null : row.get("difficulty").toString());
            view.setMarks(row.get("marks") == null ? null : ((Number) row.get("marks")).intValue());
            view.setContentFormat(ContentFormatUtil.infer(view.getQuestionText()).name());
            items.add(view);
        }

        SmeQuestionSearchResponse response = new SmeQuestionSearchResponse();
        response.setPage(safePage);
        response.setSize(safeSize);
        response.setTotal(total);
        response.setItems(items);
        return response;
    }

    // Purpose: Handles the getQuestionPreview operation for this feature.
    // Inputs: Long questionId
    // Output: SmeQuestionPreviewView
    public SmeQuestionPreviewView getQuestionPreview(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        List<QuestionOption> options = optionRepository.findByQuestionId(questionId);

        SmeQuestionPreviewView view = new SmeQuestionPreviewView();
        view.setQuestionId(question.getId());
        view.setExamId(question.getExamId());
        view.setSubjectId(question.getSubjectId());
        view.setTopicId(question.getTopicId());
        view.setChapterId(question.getChapterId());
        view.setQuestionText(question.getQuestionText());
        view.setQuestionType(SmeQuestionTypeUtil.normalizeSmeType(question.getQuestionType()));
        view.setDifficulty(question.getDifficulty());
        view.setMarks(question.getMarks());
        view.setContentFormat(ContentFormatUtil.infer(question.getQuestionText()).name());

        Map<String, Object> names = resolveNames(question);
        view.setExamName(names.get("exam") == null ? null : names.get("exam").toString());
        view.setSubjectName(names.get("subject") == null ? null : names.get("subject").toString());
        view.setTopicName(names.get("topic") == null ? null : names.get("topic").toString());
        view.setChapterName(names.get("chapter") == null ? null : names.get("chapter").toString());

        List<SmeQuestionOptionView> optionViews = options.stream()
                .map(option -> {
                    SmeQuestionOptionView opt = new SmeQuestionOptionView();
                    opt.setOptionId(option.getId());
                    opt.setOptionText(option.getOptionText());
                    opt.setOptionImageUrl(option.getOptionImageUrl());
                    opt.setCorrect(option.isCorrect());
                    return opt;
                })
                .collect(Collectors.toList());
        view.setOptions(optionViews);
        return view;
    }

    // Purpose: Handles the resolveNames operation for this feature.
    // Inputs: Question question
    // Output: Map<String, Object>
    private Map<String, Object> resolveNames(Question question) {
        Map<String, Object> names = new HashMap<>();
        if (question.getExamId() != null) {
            String examName = jdbcTemplate.query(
                    "SELECT name FROM exams WHERE id = ?",
                    rs -> rs.next() ? rs.getString("name") : null,
                    question.getExamId()
            );
            names.put("exam", examName);
        }
        if (question.getSubjectId() != null) {
            String subjectName = jdbcTemplate.query(
                "SELECT name FROM subjects WHERE id = ?",
                    rs -> rs.next() ? rs.getString("name") : null,
                    question.getSubjectId()
            );
            names.put("subject", subjectName);
        }
        if (question.getTopicId() != null) {
            String topicName = jdbcTemplate.query(
                    "SELECT name FROM topics WHERE id = ?",
                    rs -> rs.next() ? rs.getString("name") : null,
                    question.getTopicId()
            );
            names.put("topic", topicName);
        }
        if (question.getChapterId() != null) {
            String chapterName = jdbcTemplate.query(
                    "SELECT name FROM chapters WHERE id = ?",
                    rs -> rs.next() ? rs.getString("name") : null,
                    question.getChapterId()
            );
            names.put("chapter", chapterName);
        }
        return names;
    }

    // Purpose: Handles the placeholders operation for this feature.
    // Inputs: int count
    // Output: String
    private String placeholders(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> "?")
                .collect(Collectors.joining(","));
    }
}
