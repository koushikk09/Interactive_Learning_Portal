package com.interactive_learning_portal.backend.testgeneration.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.interactive_learning_portal.backend.testgeneration.entity.Chapter;
import com.interactive_learning_portal.backend.testgeneration.entity.Subject;
import com.interactive_learning_portal.backend.testgeneration.entity.Topic;
import com.interactive_learning_portal.backend.testgeneration.repository.TestGenChapterRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestGenSubjectRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestGenTopicRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TestGenSubjectRepository subjectRepository;
    private final TestGenTopicRepository topicRepository;
    private final TestGenChapterRepository chapterRepository;

    public DataInitializer(TestGenSubjectRepository subjectRepository,
                           TestGenTopicRepository topicRepository,
                           TestGenChapterRepository chapterRepository) {
        this.subjectRepository = subjectRepository;
        this.topicRepository = topicRepository;
        this.chapterRepository = chapterRepository;
    }

    @Override
    public void run(String... args) {
        Subject maths = upsertSubject("Maths");
        Subject physics = upsertSubject("Physics");
        Subject chemistry = upsertSubject("Chemistry");

        Topic algebra = upsertTopic(maths.getId(), "Algebra");
        Topic geometry = upsertTopic(maths.getId(), "Geometry");
        Topic mechanics = upsertTopic(physics.getId(), "Mechanics");
        Topic optics = upsertTopic(physics.getId(), "Optics");
        Topic organic = upsertTopic(chemistry.getId(), "Organic Chemistry");
        Topic inorganic = upsertTopic(chemistry.getId(), "Inorganic Chemistry");

        upsertChapter(maths.getId(), algebra.getId(), "Linear Equations");
        upsertChapter(maths.getId(), algebra.getId(), "Quadratic Equations");
        upsertChapter(maths.getId(), geometry.getId(), "Triangles");
        upsertChapter(maths.getId(), geometry.getId(), "Circles");

        upsertChapter(physics.getId(), mechanics.getId(), "Laws of Motion");
        upsertChapter(physics.getId(), mechanics.getId(), "Work, Power and Energy");
        upsertChapter(physics.getId(), optics.getId(), "Reflection");
        upsertChapter(physics.getId(), optics.getId(), "Refraction");

        upsertChapter(chemistry.getId(), organic.getId(), "Hydrocarbons");
        upsertChapter(chemistry.getId(), organic.getId(), "Alcohols");
        upsertChapter(chemistry.getId(), inorganic.getId(), "Periodic Table");
        upsertChapter(chemistry.getId(), inorganic.getId(), "Chemical Bonding");
    }

    private Subject upsertSubject(String name) {
        return subjectRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    Subject subject = new Subject();
                    subject.setName(name);
                    return subjectRepository.save(subject);
                });
    }

    private Topic upsertTopic(Long subjectId, String topicName) {
        return topicRepository.findBySubjectId(subjectId).stream()
                .filter(t -> t.getName() != null && t.getName().equalsIgnoreCase(topicName))
                .findFirst()
                .orElseGet(() -> {
                    Topic topic = new Topic();
                    topic.setSubjectId(subjectId);
                    topic.setName(topicName);
                    return topicRepository.save(topic);
                });
    }

    private void upsertChapter(Long subjectId, Long topicId, String chapterName) {
        if (chapterRepository.existsBySubjectIdAndTopicIdAndNameIgnoreCase(subjectId, topicId, chapterName)) {
            return;
        }
        Chapter chapter = new Chapter();
        chapter.setSubjectId(subjectId);
        chapter.setTopicId(topicId);
        chapter.setName(chapterName);
        chapterRepository.save(chapter);
    }
}
