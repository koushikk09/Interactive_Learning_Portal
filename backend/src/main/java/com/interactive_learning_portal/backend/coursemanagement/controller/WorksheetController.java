package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.WorksheetRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.WorksheetResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Worksheet;
import com.interactive_learning_portal.backend.coursemanagement.service.WorksheetService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/worksheets")
@RequiredArgsConstructor
public class WorksheetController {

    private final WorksheetService worksheetService;

    @PostMapping
    public WorksheetResponseDTO createWorksheet(@RequestBody WorksheetRequestDTO dto) {
        return worksheetService.createWorksheet(dto);
    }

    @GetMapping("/chapter/{chapterId}")
    public List<Worksheet> getWorksheets(@PathVariable Long chapterId) {
        return worksheetService.getWorksheetsByChapter(chapterId);
    }
}