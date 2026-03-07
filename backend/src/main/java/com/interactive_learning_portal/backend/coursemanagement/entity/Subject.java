package com.interactive_learning_portal.backend.coursemanagement.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    private String iconUrl;
    private Integer displayOrder;
    private Boolean isActive = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Relationship with Exam
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @Transient
    private Course course;

    @Transient
    private List<Chapter> chapters;

    public Subject() {}

    // ===== GETTERS =====

    public Long getId() { return id; }

    public String getName() { return name; }

    public String getDescription() { return description; }

    public Exam getExam() { return exam; }

    public Course getCourse() { return course; }

    public List<Chapter> getChapters() { return chapters; }

    // ===== SETTERS =====

    public void setId(Long id) { this.id = id; }

    public void setName(String name) { this.name = name; }

    public void setDescription(String description) { this.description = description; }

    public void setExam(Exam exam) { this.exam = exam; }

    public void setCourse(Course course) { this.course = course; }

    public void setChapters(List<Chapter> chapters) { this.chapters = chapters; }
}