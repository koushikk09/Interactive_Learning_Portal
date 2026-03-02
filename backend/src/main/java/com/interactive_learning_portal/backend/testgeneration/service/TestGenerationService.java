package com.interactive_learning_portal.backend.testgeneration.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.testgeneration.entity.Chapter;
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
        if (questionCount == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount is required");
        }

        Chapter chapter = catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        int requestedCount = questionCount;

        List<Question> questions = questionRepository.findBySubjectIdAndTopicIdAndChapterId(
                subjectId,
                topicId,
                Math.toIntExact(chapterId)
        );

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions found for subject/topic/chapter");
        }
        if (requestedCount > questions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested questionCount exceeds available questions: " + questions.size()
            );
        }

        if (questions.size() > requestedCount) {
            questions = questions.subList(0, requestedCount);
        }

        Test test = new Test();
        test.setTestName(testName);
        test.setTestType(TestType.PRACTICE);
        test.setStatus(Status.ACTIVE);
        test.setCreatedAt(LocalDateTime.now());
        test.setDurationMinutes(null);
        test.setChapterId(chapterId);
        test.setChapterName(chapter.getName());

        int totalMarks = questions.stream()
                .mapToInt(q -> {
                    Integer marks = q.getMarks();
                    return marks != null ? marks : 1;
                })
                .sum();

        test.setTotalMarks(totalMarks);

        List<TestQuestion> testQuestions = questions.stream()
                .map(q -> {
                    TestQuestion tq = new TestQuestion();
                    tq.setQuestion(q);
                    tq.setTest(test);
                    return tq;
                })
                .collect(Collectors.toList());

        test.setTestQuestions(testQuestions);

        return testRepository.save(test);
    }

    public Test createCustomTest(String testName,
                                 Long subjectId,
                                 Long topicId,
                                 Long chapterId,
                                 Difficulty difficulty,
                                 Integer questionCount,
                                 Integer durationMinutes) {
        if (questionCount == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount is required");
        }
        if (durationMinutes == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationMinutes is required");
        }

        Chapter chapter = catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        int requestedCount = questionCount;
        int durationMins = durationMinutes;

        List<Question> questions = questionRepository.findBySubjectIdAndTopicIdAndChapterIdAndDifficulty(
                subjectId,
                topicId,
                Math.toIntExact(chapterId),
                difficulty.name()
        );

        if (questions.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No questions found for subject/topic/chapter/difficulty"
            );
        }
        if (requestedCount > questions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested questionCount exceeds available questions: " + questions.size()
            );
        }

        Collections.shuffle(questions);
        questions = questions.subList(0, requestedCount);

        Test test = new Test();
        test.setTestName(testName);
        test.setTestType(TestType.CUSTOM);
        test.setStatus(Status.ACTIVE);
        test.setCreatedAt(LocalDateTime.now());
        test.setDurationMinutes(durationMins);
        test.setChapterId(chapterId);
        test.setChapterName(chapter.getName());

        List<TestQuestion> testQuestions = questions.stream()
                .map(q -> {
                    TestQuestion tq = new TestQuestion();
                    tq.setQuestion(q);
                    tq.setTest(test);
                    return tq;
                })
                .collect(Collectors.toList());

        int totalMarks = testQuestions.stream()
                .map(TestQuestion::getQuestion)
                .mapToInt(q -> q.getMarks() != null ? q.getMarks() : 1)
                .sum();

        test.setTotalMarks(totalMarks);
        test.setTestQuestions(testQuestions);

        return testRepository.save(test);
    }

    public List<Test> getAllTests() {
        return testRepository.findAll();
    }

    public Test getTestById(Long testId) {
        return testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }
}
