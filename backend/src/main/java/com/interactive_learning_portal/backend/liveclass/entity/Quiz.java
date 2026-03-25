/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "quizzes")
// Feature: Liveclass module component
public class Quiz {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "quiz_id")
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "class_id", nullable = false)
    private LiveClass liveClass;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Column(name = "title", length = 150)
    private String title;

    @Column(name = "total_marks")
    private Integer totalMarks;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "live_class_ended", nullable = false)
    private Boolean liveClassEnded = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (isActive == null) {
            isActive = true;
        }
        if (liveClassEnded == null) {
            liveClassEnded = false;
        }
    }

/**
 * Purpose: Gets id.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
    }

/**
 * Purpose: Sets id.
 * Inputs: Long id
 * Output: void
 */
    public void setId(Long id) {
        this.id = id;
    }

/**
 * Purpose: Gets quiz id.
 * Inputs: None
 * Output: Long
 */
    public Long getQuizId() {
        return id;
    }

/**
 * Purpose: Sets quiz id.
 * Inputs: Long quizId
 * Output: void
 */
    public void setQuizId(Long quizId) {
        this.id = quizId;
    }

/**
 * Purpose: Gets live class.
 * Inputs: None
 * Output: LiveClass
 */
    public LiveClass getLiveClass() {
        return liveClass;
    }

/**
 * Purpose: Sets live class.
 * Inputs: LiveClass liveClass
 * Output: void
 */
    public void setLiveClass(LiveClass liveClass) {
        this.liveClass = liveClass;
    }

    // Kept for compatibility with existing request field name classId.
/**
 * Purpose: Gets class id.
 * Inputs: None
 * Output: Long
 */
    public Long getClassId() {
        return liveClass != null ? liveClass.getId() : null;
    }

/**
 * Purpose: Sets class id.
 * Inputs: Long classId
 * Output: void
 */
    public void setClassId(Long classId) {
        if (classId == null) {
            this.liveClass = null;
            return;
        }
        if (this.liveClass == null) {
            this.liveClass = new LiveClass();
        }
        this.liveClass.setId(classId);
    }

/**
 * Purpose: Gets teacher.
 * Inputs: None
 * Output: Teacher
 */
    public Teacher getTeacher() {
        return teacher;
    }

/**
 * Purpose: Sets teacher.
 * Inputs: Teacher teacher
 * Output: void
 */
    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

/**
 * Purpose: Gets teacher id.
 * Inputs: None
 * Output: Long
 */
    public Long getTeacherId() {
        return teacher != null ? teacher.getId() : null;
    }

/**
 * Purpose: Sets teacher id.
 * Inputs: Long teacherId
 * Output: void
 */
    public void setTeacherId(Long teacherId) {
        if (teacherId == null) {
            this.teacher = null;
            return;
        }
        if (this.teacher == null) {
            this.teacher = new Teacher();
        }
        this.teacher.setId(teacherId);
    }

/**
 * Purpose: Gets title.
 * Inputs: None
 * Output: String
 */
    public String getTitle() {
        return title;
    }

/**
 * Purpose: Sets title.
 * Inputs: String title
 * Output: void
 */
    public void setTitle(String title) {
        this.title = title;
    }

/**
 * Purpose: Gets total marks.
 * Inputs: None
 * Output: Integer
 */
    public Integer getTotalMarks() {
        return totalMarks;
    }

/**
 * Purpose: Sets total marks.
 * Inputs: Integer totalMarks
 * Output: void
 */
    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

/**
 * Purpose: Gets duration minutes.
 * Inputs: None
 * Output: Integer
 */
    public Integer getDurationMinutes() {
        return durationMinutes;
    }

/**
 * Purpose: Sets duration minutes.
 * Inputs: Integer durationMinutes
 * Output: void
 */
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

/**
 * Purpose: Gets is active.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getIsActive() {
        return isActive;
    }

/**
 * Purpose: Sets is active.
 * Inputs: Boolean active
 * Output: void
 */
    public void setIsActive(Boolean active) {
        isActive = active;
    }

/**
 * Purpose: Gets live class ended.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getLiveClassEnded() {
        return liveClassEnded;
    }

/**
 * Purpose: Sets live class ended.
 * Inputs: Boolean liveClassEnded
 * Output: void
 */
    public void setLiveClassEnded(Boolean liveClassEnded) {
        this.liveClassEnded = liveClassEnded;
    }

/**
 * Purpose: Gets created at.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

/**
 * Purpose: Sets created at.
 * Inputs: LocalDateTime createdAt
 * Output: void
 */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
