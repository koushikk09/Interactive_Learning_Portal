package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.coursemanagement.repository.ChapterRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.TopicRepository;

@Service
public class CatalogService {

    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;
    private final ChapterRepository chapterRepository;

    public CatalogService(SubjectRepository subjectRepository,
            TopicRepository topicRepository,
            ChapterRepository chapterRepository) {
        this.subjectRepository = subjectRepository;
        this.topicRepository = topicRepository;
        this.chapterRepository = chapterRepository;
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public List<Topic> getTopicsBySubject(Long subjectId) {
        validateSubject(subjectId);
        return topicRepository.findBySubject_Id(subjectId);
    }

    public List<Chapter> getChaptersByTopic(Long subjectId, Long topicId) {
        validateSubjectAndTopic(subjectId, topicId);
        return chapterRepository.findByTopic_Id(topicId);
    }

    public List<Chapter> getChaptersBySubjectAndTopic(Long subjectId, Long topicId) {
        return getChaptersByTopic(subjectId, topicId);
    }

    public Subject validateSubject(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Invalid subjectId: " + subjectId));
    }

    public Topic validateSubjectAndTopic(Long subjectId, Long topicId) {
        Subject subject = validateSubject(subjectId);
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Invalid topicId: " + topicId));
        if (topic.getSubject() == null || !topic.getSubject().getId().equals(subject.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Topic does not belong to subject");
        }
        return topic;
    }

    public Chapter validateSubjectTopicAndChapter(Long subjectId,
            Long topicId,
            Long chapterId) {
        validateSubjectAndTopic(subjectId, topicId);

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Invalid chapterId: " + chapterId));

        if (chapter.getTopic() == null || !chapter.getTopic().getId().equals(topicId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chapter does not belong to topic");
        }

        return chapter;
    }
}
