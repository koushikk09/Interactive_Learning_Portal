package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.repository.ChapterRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChapterService {

    private final ChapterRepository repository;

    public ChapterService(ChapterRepository repository) {
        this.repository = repository;
    }

    public Chapter saveChapter(Chapter chapter) {
        return repository.save(chapter);
    }

    public List<Chapter> getAllChapters() {
        return repository.findAll();
    }
}