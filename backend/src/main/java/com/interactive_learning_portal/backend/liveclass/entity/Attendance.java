package com.interactive_learning_portal.backend.liveclass.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
    @Column(name = "id")
    private Long id;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "live_class_id", nullable = false)
    private LiveClass liveClass;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", nullable = false)
    private AttendanceStatus status;

    public Attendance() {}

    public Attendance(LiveClass liveClass, Long studentId, AttendanceStatus status) {
        this.liveClass = liveClass;
        setStudentId(studentId);
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public LiveClass getLiveClass() {
        return liveClass;
    }

    public void setLiveClass(LiveClass liveClass) {
        this.liveClass = liveClass;
    }

    public Long getLiveClassId() {
        return liveClass != null ? liveClass.getId() : null;
    }

    public void setLiveClassId(Long liveClassId) {
        if (liveClassId == null) {
            this.liveClass = null;
            return;
        }
        LiveClass ref = new LiveClass();
        ref.setId(liveClassId);
        this.liveClass = ref;
    }

    public Long getStudentId() {
        return student != null ? student.getId() : null;
    }

    public void setStudentId(Long studentId) {
        if (studentId == null) {
            this.student = null;
            return;
        }
        Student ref = new Student();
        ref.setId(studentId);
        this.student = ref;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}

