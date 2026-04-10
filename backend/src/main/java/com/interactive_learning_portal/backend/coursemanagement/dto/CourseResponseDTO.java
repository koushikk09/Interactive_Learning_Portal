package com.interactive_learning_portal.backend.coursemanagement.dto;

import java.math.BigDecimal;

public class CourseResponseDTO {

    private Long id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private BigDecimal price;
    private Integer validityDays;

    // ✅ Add these
    private Long examId;
    private Long subjectId;
    private Long courseTypeId;
    private Long createdBy;

    private Boolean isActive;
    private Integer enrollmentCount;
    private Long teacherId;

    public CourseResponseDTO() {
    }

    // Minimal constructor (already correct)
    public CourseResponseDTO(Long id, String title) {
        this.id = id;
        this.title = title;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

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

    public Long getCreatedBy() {
        return createdBy;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public Integer getEnrollmentCount() {
        return enrollmentCount;
    }

    // Setters

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setValidityDays(Integer validityDays) {
        this.validityDays = validityDays;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setCourseTypeId(Long courseTypeId) {
        this.courseTypeId = courseTypeId;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public void setEnrollmentCount(Integer enrollmentCount) {
        this.enrollmentCount = enrollmentCount;
    }


}