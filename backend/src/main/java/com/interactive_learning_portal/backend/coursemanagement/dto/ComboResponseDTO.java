package com.interactive_learning_portal.backend.coursemanagement.dto;

public class ComboResponseDTO {

    private Long comboId;
    private Long includedCourseId;
    private String includedCourseTitle;

    public ComboResponseDTO() {}

    public ComboResponseDTO(Long comboId, Long includedCourseId, String includedCourseTitle) {
        this.comboId = comboId;
        this.includedCourseId = includedCourseId;
        this.includedCourseTitle = includedCourseTitle;
    }

    public Long getComboId() { return comboId; }
    public Long getIncludedCourseId() { return includedCourseId; }

    public void setComboId(Long comboId) { this.comboId = comboId; }
}