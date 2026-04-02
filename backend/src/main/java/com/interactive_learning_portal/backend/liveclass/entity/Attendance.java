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
public class Attendance {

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

    // ðŸ”¹ Constructors
    public Attendance() {
    }

    public Attendance(LiveClass liveClass, Student student, AttendanceStatus status) {
        this.liveClass = liveClass;
        this.student = student;
        this.status = status;
    }

    // ðŸ”¹ Getters and Setters
    public Long getId() {
        return id;
    }

    public LiveClass getLiveClass() {
        return liveClass;
    }

    public void setLiveClass(LiveClass liveClass) {
        this.liveClass = liveClass;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Long getStudentId() {
        return student != null ? student.getId() : null;
    }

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

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}

