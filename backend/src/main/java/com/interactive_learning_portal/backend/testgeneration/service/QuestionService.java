package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final CatalogService catalogService;

    public QuestionService(QuestionRepository questionRepository,
                           CatalogService catalogService) {
        this.questionRepository = questionRepository;
        this.catalogService = catalogService;
    }

    public Question saveQuestion(Question question) {
        validateQuestionCatalog(question);
        attachQuestionToOptions(question);
        return questionRepository.save(question);
    }

    @Transactional
    public List<Question> saveQuestions(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questions list cannot be empty");
        }
        questions.forEach(this::validateQuestionCatalog);
        questions.forEach(this::attachQuestionToOptions);
        return questionRepository.saveAll(questions);
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsBySubjectAndTopic(Long subjectId, Long topicId) {
        catalogService.validateSubjectAndTopic(subjectId, topicId);
        return questionRepository.findBySubjectIdAndTopicId(subjectId, topicId);
    }

    public List<Question> getQuestionsBySubjectTopicAndChapter(Long subjectId,
                                                               Long topicId,
                                                               Long chapterId) {
        catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        return questionRepository.findBySubjectIdAndTopicIdAndChapterId(subjectId, topicId, Math.toIntExact(chapterId));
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
}
