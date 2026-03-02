package com.interactive_learning_portal.backend.liveclass.entity;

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

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", nullable = false)
    private AttendanceStatus status;

    // ðŸ”¹ Constructors
    public Attendance() {
    }

    public Attendance(LiveClass liveClass, Long studentId, AttendanceStatus status) {
        this.liveClass = liveClass;
        this.studentId = studentId;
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

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}

