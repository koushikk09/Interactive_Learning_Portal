package com.interactive_learning_portal.backend.coursemanagement.dto;

import java.util.List;

public class CourseTypeHierarchyResponseDTO {

    private Long courseTypeId;
    private String courseTypeName;

    private List<CourseResponseDTO> courses;

    public CourseTypeHierarchyResponseDTO() {}

    public Long getCourseTypeId() { return courseTypeId; }
    public String getCourseTypeName() { return courseTypeName; }

    public void setCourseTypeId(Long courseTypeId) {
        this.courseTypeId = courseTypeId;
    }

    public void setCourseTypeName(String courseTypeName) {
        this.courseTypeName = courseTypeName;
    }

    public List<CourseResponseDTO> getCourses() {
        return courses;
    }

    public void setCourses(List<CourseResponseDTO> courses) {
        this.courses = courses;
    }
}