/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import jakarta.persistence.*;

@Entity
@Table(
        name = "attendance",
        uniqueConstraints = @UniqueConstraint(columnNames = {"live_class_id", "student_id"})
)
// Feature: Liveclass module component
public class Attendance {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ðŸ”¹ Many students can belong to one live class
    @ManyToOne
    @JoinColumn(name = "live_class_id", nullable = false)
    private LiveClass liveClass;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", nullable = false)
    private AttendanceStatus status;

    @Column(name = "attended_seconds", nullable = false)
    private Long attendedSeconds = 0L;

    // ðŸ”¹ Constructors
/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: None
 * Output: Instance of class
 */
    public Attendance() {
    }

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveClass liveClass, Student student, AttendanceStatus status
 * Output: Instance of class
 */
    public Attendance(LiveClass liveClass, Student student, AttendanceStatus status) {
        this.liveClass = liveClass;
        this.student = student;
        this.status = status;
    }

    // ðŸ”¹ Getters and Setters
/**
 * Purpose: Gets id.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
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

/**
 * Purpose: Gets student.
 * Inputs: None
 * Output: Student
 */
    public Student getStudent() {
        return student;
    }

/**
 * Purpose: Sets student.
 * Inputs: Student student
 * Output: void
 */
    public void setStudent(Student student) {
        this.student = student;
    }

/**
 * Purpose: Gets student id.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() {
        return student != null ? student.getId() : null;
    }

/**
 * Purpose: Sets student id.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) {
        if (studentId == null) {
            this.student = null;
            return;
        }
        if (this.student == null) {
            this.student = new Student();
        }
        this.student.setId(studentId);
    }

/**
 * Purpose: Gets status.
 * Inputs: None
 * Output: AttendanceStatus
 */
    public AttendanceStatus getStatus() {
        return status;
    }

/**
 * Purpose: Sets status.
 * Inputs: AttendanceStatus status
 * Output: void
 */
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

/**
 * Purpose: Gets attended seconds.
 * Inputs: None
 * Output: Long
 */
    public Long getAttendedSeconds() {
        return attendedSeconds;
    }

/**
 * Purpose: Sets attended seconds.
 * Inputs: Long attendedSeconds
 * Output: void
 */
    public void setAttendedSeconds(Long attendedSeconds) {
        this.attendedSeconds = attendedSeconds == null ? 0L : attendedSeconds;
    }
}
