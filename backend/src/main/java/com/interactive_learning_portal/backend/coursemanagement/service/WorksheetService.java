package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.WorksheetRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.WorksheetResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Worksheet;
import com.interactive_learning_portal.backend.coursemanagement.repository.ChapterRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.WorksheetRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorksheetService {

    private final WorksheetRepository worksheetRepository;
    private final ChapterRepository chapterRepository;

    public WorksheetResponseDTO createWorksheet(WorksheetRequestDTO dto) {

        Chapter chapter = chapterRepository.findById(dto.getChapterId())
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        Worksheet worksheet = new Worksheet();
        worksheet.setTitle(dto.getTitle());
        worksheet.setFileUrl(dto.getFileUrl());
        worksheet.setChapter(chapter);

        Worksheet saved = worksheetRepository.save(worksheet);

        WorksheetResponseDTO response = new WorksheetResponseDTO();
        response.setId(saved.getId());
        response.setTitle(saved.getTitle());
        response.setFileUrl(saved.getFileUrl());
        response.setChapterId(chapter.getId());

        return response;
    }

    public List<Worksheet> getWorksheetsByChapter(Long chapterId) {
        return worksheetRepository.findByChapterId(chapterId);
    }
}