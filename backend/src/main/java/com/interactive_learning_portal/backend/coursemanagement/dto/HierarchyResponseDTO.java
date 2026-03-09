package com.interactive_learning_portal.backend.coursemanagement.dto;

import java.util.List;

public class HierarchyResponseDTO {

    private Long examId;
    private String examName;
    private List<SubjectResponseDTO> subjects;

    public HierarchyResponseDTO(Long examId, String examName, List<SubjectResponseDTO> subjects) {
        this.examId = examId;
        this.examName = examName;
        this.subjects = subjects;
    }

    public Long getExamId() {
        return examId;
    }

    public String getExamName() {
        return examName;
    }

    public List<SubjectResponseDTO> getSubjects() {
        return subjects;
    }
}