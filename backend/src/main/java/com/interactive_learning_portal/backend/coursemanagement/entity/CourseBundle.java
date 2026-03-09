package com.interactive_learning_portal.backend.coursemanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "course_bundles")
public class CourseBundle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Combo course (parent)
    @ManyToOne
    @JoinColumn(name = "bundle_course_id")
    private Course bundleCourse;

    // Included course
    @ManyToOne
    @JoinColumn(name = "included_course_id")
    private Course includedCourse;

    public CourseBundle() {}

    public Long getId() {
        return id;
    }

    public Course getBundleCourse() {
        return bundleCourse;
    }

    public void setBundleCourse(Course bundleCourse) {
        this.bundleCourse = bundleCourse;
    }

    public Course getIncludedCourse() {
        return includedCourse;
    }

    public void setIncludedCourse(Course includedCourse) {
        this.includedCourse = includedCourse;
    }
}