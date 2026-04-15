package com.interactive_learning_portal.backend.coursemanagement.entity;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Where;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Where(clause = "is_deleted = false")
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    private BigDecimal price;

    @Column(name = "validity_days")
    private Integer validityDays;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "is_active")
    private Boolean isActive = false ;

    @Column(name = "enrollment_count")
    private Integer enrollmentCount = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ================= RELATIONSHIPS =================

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

    // Course created by user
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    // Optional: used for API response
    @Transient
    private List<Subject> subjects;

    @ManyToOne
    @JoinColumn(name = "teacher_id",nullable=true)
    private Teacher teacher;
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @OneToMany(mappedBy = "course")
    private List<Enrollment> enrollments;
}