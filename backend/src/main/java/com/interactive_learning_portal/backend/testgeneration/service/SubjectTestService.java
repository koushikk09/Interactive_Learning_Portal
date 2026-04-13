package com.interactive_learning_portal.backend.testgeneration.service;

import com.interactive_learning_portal.backend.testgeneration.dto.*;
import com.interactive_learning_portal.backend.testgeneration.entity.*;
import com.interactive_learning_portal.backend.testgeneration.enums.*;
import com.interactive_learning_portal.backend.testgeneration.repository.*;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubjectTestService {

    private final TestRepository testRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final QuestionRepository questionRepository;

    public SubjectTestService(TestRepository testRepository,
                              TestQuestionRepository testQuestionRepository,
                              QuestionRepository questionRepository) {
        this.testRepository = testRepository;
        this.testQuestionRepository = testQuestionRepository;
        this.questionRepository = questionRepository;
    }

    // ✅ CREATE TEST
    public InstructorSubjectTestView createTest(
            InstructorSubjectTestCreateRequest request,
            Long instructorId) {

        if (request.examId == null || request.subjectId == null) {
            throw new RuntimeException("Exam and Subject are required");
        }

        Test test = new Test();
        test.setExamId(request.examId);
        test.setSubjectId(request.subjectId);
        test.setCreatedBy(instructorId);

        // ✅ use only existing enum
        test.setStatus(Status.DRAFT);

        testRepository.save(test);

        if (request.questionIds != null && !request.questionIds.isEmpty()) {
            addQuestionsInternal(test, request.questionIds);
        }

        return mapToView(test);
    }

    // ✅ ADD QUESTIONS
    public InstructorSubjectTestView addQuestions(
            Long testId,
            SubjectTestAddQuestionsRequest request,
            Long instructorId) {

        Test test = getOwnedTest(testId, instructorId);

        addQuestionsInternal(test, request.questionIds);

        return mapToView(test);
    }

    // ✅ REPLACE QUESTIONS
    public InstructorSubjectTestView replaceQuestions(
            Long testId,
            SubjectTestAddQuestionsRequest request,
            Long instructorId) {

        Test test = getOwnedTest(testId, instructorId);

        // ✅ remove old (no custom repo method)
        List<TestQuestion> existing = testQuestionRepository.findByTestId(testId);
        testQuestionRepository.deleteAll(existing);

        addQuestionsInternal(test, request.questionIds);

        return mapToView(test);
    }

    // ✅ REMOVE QUESTIONS
    public InstructorSubjectTestView removeQuestions(
            Long testId,
            SubjectTestRemoveQuestionsRequest request,
            Long instructorId) {

        Test test = getOwnedTest(testId, instructorId);

        List<TestQuestion> existing = testQuestionRepository.findByTestId(testId);

        List<TestQuestion> toRemove = existing.stream()
                .filter(tq -> request.questionIds.contains(tq.getQuestion().getId()))
                .toList();

        testQuestionRepository.deleteAll(toRemove);

        recalculateMarks(test);

        return mapToView(test);
    }

    // ✅ UPDATE TEST
    public InstructorSubjectTestView updateTest(
            Long testId,
            SubjectTestUpdateRequest request,
            Long instructorId) {

        Test test = getOwnedTest(testId, instructorId);

        if (request.examId != null) test.setExamId(request.examId);
        if (request.subjectId != null) test.setSubjectId(request.subjectId);

        testRepository.save(test);

        return mapToView(test);
    }

    // ✅ GET TEST (secure)
    public InstructorSubjectTestView getTest(Long testId, Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);
        return mapToView(test);
    }

    // ✅ LIST TESTS
    public List<InstructorSubjectTestView> listTests(Long instructorId, Long subjectId) {

        List<Test> tests = testRepository.findByCreatedBy(instructorId);

        return tests.stream()
                .filter(t -> subjectId == null ||
                        (t.getSubjectId() != null && t.getSubjectId().equals(subjectId)))
                .map(this::mapToView)
                .collect(Collectors.toList());
    }

    // ✅ PUBLISH TEST (no start/end time since not in entity)
    public InstructorSubjectTestView publishTest(
            Long testId,
            SubjectTestScheduleRequest request,
            Long instructorId) {

        Test test = getOwnedTest(testId, instructorId);

        // ✅ only status update
        test.setStatus(Status.ACTIVE);

        testRepository.save(test);

        return mapToView(test);
    }

    // ✅ DELETE TEST (safe)
    public void deleteTest(Long testId, Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);

        // ✅ use existing status only
        test.setStatus(Status.INACTIVE); // change if your enum differs

        testRepository.save(test);
    }

    // ============================
    // 🔒 INTERNAL METHODS
    // ============================

    private void addQuestionsInternal(Test test, List<Long> questionIds) {

        List<TestQuestion> existing = testQuestionRepository.findByTestId(test.getId());

        List<Long> existingIds = existing.stream()
                .map(tq -> tq.getQuestion().getId())
                .toList();

        List<Question> questions = questionRepository.findAllById(questionIds);

        // ✅ validation
        if (questions.size() != questionIds.size()) {
            throw new RuntimeException("Some questions not found");
        }

        List<TestQuestion> mappings = questions.stream()
                .filter(q -> !existingIds.contains(q.getId()))
                .map(q -> {
                    TestQuestion tq = new TestQuestion();
                    tq.setTest(test);
                    tq.setQuestion(q);
                    return tq;
                }).toList();

        testQuestionRepository.saveAll(mappings);

        recalculateMarks(test);
    }

    private void recalculateMarks(Test test) {

        List<TestQuestion> mappings = testQuestionRepository.findByTestId(test.getId());

        int totalMarks = mappings.stream()
                .map(tq -> tq.getQuestion().getMarks())
                .mapToInt(Integer::intValue)
                .sum();

        test.setTotalMarks(totalMarks);
        testRepository.save(test);
    }

    private Test getOwnedTest(Long testId, Long instructorId) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found"));

        if (!test.getCreatedBy().equals(instructorId)) {
            throw new RuntimeException("Unauthorized access");
        }

        return test;
    }

    private InstructorSubjectTestView mapToView(Test test) {

        InstructorSubjectTestView view = new InstructorSubjectTestView();

        view.testId = test.getId();
        view.examId = test.getExamId();
        view.subjectId = test.getSubjectId();
        view.status = test.getStatus().name();
        view.totalMarks = test.getTotalMarks();

        return view;
    }
}