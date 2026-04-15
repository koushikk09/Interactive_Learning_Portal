package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseRequestDTO {

    private String title;
    private String description;
    private String thumbnailUrl;
    private BigDecimal price;
    private Integer validityDays;

    private Long examId;
    private Long subjectId;
    private Long courseTypeId;
    private Long teacherId;
    private Boolean isActive;

    // Getters

    public String getTitle() {
        return title;
    }

    public Long getTeacherId(){
        return teacherId;
    }

    public String getDescription() {
        return description;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getValidityDays() {
        return validityDays;
    }

    public Long getExamId() {
        return examId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public Long getCourseTypeId() {
        return courseTypeId;
    }

    public Boolean getIsActive() { return isActive; }
}