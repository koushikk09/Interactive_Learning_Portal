package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.testgeneration.entity.Chapter;
import com.interactive_learning_portal.backend.testgeneration.entity.Subject;
import com.interactive_learning_portal.backend.testgeneration.entity.Topic;
import com.interactive_learning_portal.backend.testgeneration.repository.TestGenChapterRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestGenSubjectRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestGenTopicRepository;

@Service
public class CatalogService {

    private final TestGenSubjectRepository subjectRepository;
    private final TestGenTopicRepository topicRepository;
    private final TestGenChapterRepository chapterRepository;

    public CatalogService(TestGenSubjectRepository subjectRepository,
                          TestGenTopicRepository topicRepository,
                          TestGenChapterRepository chapterRepository) {
        this.subjectRepository = subjectRepository;
        this.topicRepository = topicRepository;
        this.chapterRepository = chapterRepository;
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public List<Topic> getTopicsBySubject(Long subjectId) {
        if (!subjectRepository.existsById(subjectId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid subjectId: " + subjectId);
        }
        return topicRepository.findBySubjectId(subjectId);
    }

    public List<Chapter> getChaptersBySubjectAndTopic(Long subjectId, Long topicId) {
        validateSubjectAndTopic(subjectId, topicId);
        return chapterRepository.findBySubjectIdAndTopicId(subjectId, topicId);
    }

    public void validateSubjectAndTopic(Long subjectId, Long topicId) {
        if (!subjectRepository.existsById(subjectId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid subjectId: " + subjectId);
        }
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid topicId: " + topicId));
        if (!subjectId.equals(topic.getSubjectId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "topicId does not belong to subjectId");
        }
    }

    public Chapter validateSubjectTopicAndChapter(Long subjectId, Long topicId, Long chapterId) {
        validateSubjectAndTopic(subjectId, topicId);

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid chapterId: " + chapterId));

        if (!subjectId.equals(chapter.getSubjectId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "chapterId does not belong to subjectId");
        }
        if (!topicId.equals(chapter.getTopicId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "chapterId does not belong to topicId");
        }

        return chapter;
    }
}
