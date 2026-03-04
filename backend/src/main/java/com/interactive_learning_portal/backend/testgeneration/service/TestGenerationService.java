package com.interactive_learning_portal.backend.testgeneration.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.entity.TestQuestion;
import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;
import com.interactive_learning_portal.backend.testgeneration.enums.Status;
import com.interactive_learning_portal.backend.testgeneration.enums.TestType;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestRepository;

@Service
public class TestGenerationService {

    private final QuestionRepository questionRepository;
    private final TestRepository testRepository;
    private final CatalogService catalogService;

    public TestGenerationService(QuestionRepository questionRepository,
            TestRepository testRepository,
            CatalogService catalogService) {
        this.questionRepository = questionRepository;
        this.testRepository = testRepository;
        this.catalogService = catalogService;
    }

    public Test createPracticeTest(String testName,
            Long subjectId,
            Long topicId,
            Long chapterId,
            Integer questionCount) {

        if (questionCount == null || questionCount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount is required");
        }

        Chapter chapter =
                catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);

        List<Question> questions =
                questionRepository.findBySubjectIdAndTopicIdAndChapterId(
                        subjectId,
                        topicId,
                        Math.toIntExact(chapter.getId()));

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions found");
        }

        if (questionCount > questions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested questionCount exceeds available questions");
        }

        questions = questions.subList(0, questionCount);

        return buildAndSaveTest(testName, TestType.PRACTICE, chapter, questions, null);
    }

    public Test createCustomTest(String testName,
            Long subjectId,
            Long topicId,
            Long chapterId,
            Difficulty difficulty,
            Integer questionCount,
            Integer durationMinutes) {
        if (difficulty == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "difficulty is required");
        }
        if (questionCount == null || questionCount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount is required");
        }
        if (durationMinutes == null || durationMinutes <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationMinutes is required");
        }

        Chapter chapter =
                catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);

        List<Question> questions =
                questionRepository.findBySubjectIdAndTopicIdAndChapterIdAndDifficulty(
                        subjectId,
                        topicId,
                        Math.toIntExact(chapter.getId()),
                        difficulty.name());

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions found");
        }

        Collections.shuffle(questions);
        questions = questions.subList(0, Math.min(questionCount, questions.size()));

        return buildAndSaveTest(testName, TestType.CUSTOM, chapter, questions, durationMinutes);
    }

    public List<Test> getAllTests() {
        return testRepository.findAll();
    }

    public Test getTestById(Long testId) {
        return testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    private Test buildAndSaveTest(String testName,
            TestType testType,
            Chapter chapter,
            List<Question> questions,
            Integer durationMinutes) {

        Test test = new Test();
        test.setTestName(testName);
        test.setTestType(testType);
        test.setStatus(Status.PUBLISHED);
        test.setCreatedAt(LocalDateTime.now());
        test.setDurationMinutes(durationMinutes);
        test.setChapterId(chapter.getId());
        test.setChapterName(chapter.getTitle());
        test.setCourseId(questions.isEmpty() || questions.get(0).getCourseId() == null
                ? 1L
                : questions.get(0).getCourseId().longValue());
        test.setCreatedBy(1L);
        test.setCreatedRole("STUDENT");
        test.setTotalQuestions(questions.size());

        List<TestQuestion> testQuestions = questions.stream()
                .map(q -> {
                    TestQuestion tq = new TestQuestion();
                    tq.setQuestion(q);
                    tq.setTest(test);
                    tq.setMarks(q.getMarks() != null ? q.getMarks() : 1);
                    return tq;
                })
                .collect(Collectors.toList());

        int totalMarks = questions.stream()
                .mapToInt(q -> q.getMarks() != null ? q.getMarks() : 1)
                .sum();

        test.setTotalMarks(totalMarks);
        test.setTestQuestions(testQuestions);

        return testRepository.save(test);
    }
}
