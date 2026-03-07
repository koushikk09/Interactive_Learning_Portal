package com.interactive_learning_portal.backend.coursemanagement.dto;

public class SubjectRequestDTO {

    private String name;
    private String description;
    private String iconUrl;
    private Long examId;

    public SubjectRequestDTO() {}

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIconUrl() { return iconUrl; }
    public Long getExamId() { return examId; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
    public void setExamId(Long examId) { this.examId = examId; }
}