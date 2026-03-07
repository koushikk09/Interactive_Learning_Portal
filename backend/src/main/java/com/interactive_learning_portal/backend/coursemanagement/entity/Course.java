package com.interactive_learning_portal.backend.coursemanagement.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // Many courses belong to one exam
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    // Many courses belong to one subject
    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject;

    // Many courses belong to one course type
    @ManyToOne
    @JoinColumn(name = "course_type_id")
    private CourseType courseType;

    public Course() {}

    // getters and setters

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public CourseType getCourseType() {
        return courseType;
    }

    public void setCourseType(CourseType courseType) {
        this.courseType = courseType;
    }
}