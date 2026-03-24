/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.interactive_learning_portal.backend.liveclass.converter.LiveClassStatusConverter;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.util.MultiFormatLocalDateTimeDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Convert;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "live_classes")
// Feature: Liveclass module component
public class LiveClass {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "scheduled_time", nullable = false)
    @JsonDeserialize(using = MultiFormatLocalDateTimeDeserializer.class)
    private LocalDateTime scheduledTime;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "meeting_link", columnDefinition = "TEXT")
    private String meetingLink;

    @Column(name = "allow_recording", nullable = false)
    private Boolean allowRecording;

    @Convert(converter = LiveClassStatusConverter.class)
    @Column(nullable = false)
    private LiveClassStatus status;

    @Transient
    private Boolean isLive;

    @Column(name = "recording_url", length = 500)
    private String recordingUrl;

    @Column(name = "recording_duration_minutes")
    private Integer recordingDurationMinutes;

    @Column(name = "total_attended")
    private Integer totalAttended;

    @Column(name = "attendance_percentage", precision = 5, scale = 2)
    private BigDecimal attendancePercentage;

/**
 * Purpose: Sets the provided value.
 * Inputs: ) { return id; } public void setId(Long id) { this.id = id; } public Course getCourse() { return course; } public void setCourse(Course course) { this.course = course; } public Subject getSubject() { return subject; } public void setSubject(Subject subject) { this.subject = subject; } public Teacher getTeacher() { return teacher; } public void setTeacher(Teacher teacher) { this.teacher = teacher; } public Long getCourseId() { return course != null ? course.getId() : null; } public void setCourseId(Long courseId
 * Output: Long getId() { return id; } public void setId(Long id) { this.id = id; } public Course getCourse() { return course; } public void setCourse(Course course) { this.course = course; } public Subject getSubject() { return subject; } public void setSubject(Subject subject) { this.subject = subject; } public Teacher getTeacher() { return teacher; } public void setTeacher(Teacher teacher) { this.teacher = teacher; } public Long getCourseId() { return course != null ? course.getId() : null; } public void
 */
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public Teacher getTeacher() { return teacher; }
    public void setTeacher(Teacher teacher) { this.teacher = teacher; }

    public Long getCourseId() { return course != null ? course.getId() : null; }
    public void setCourseId(Long courseId) {
        if (courseId == null) {
            this.course = null;
            return;
        }
        if (this.course == null) {
            this.course = new Course();
        }
        this.course.setId(courseId);
    }


/**
 * Purpose: Sets the provided value.
 * Inputs: ) { return subject != null ? subject.getId() : null; } public void setSubjectId(Long subjectId
 * Output: Long getSubjectId() { return subject != null ? subject.getId() : null; } public void
 */
    public Long getSubjectId() { return subject != null ? subject.getId() : null; }
    public void setSubjectId(Long subjectId) {
        if (subjectId == null) {
            this.subject = null;
            return;
        }
        if (this.subject == null) {
            this.subject = new Subject();
        }
        this.subject.setId(subjectId);
    }


/**
 * Purpose: Sets the provided value.
 * Inputs: ) { return teacher != null ? teacher.getId() : null; } public void setTeacherId(Long teacherId
 * Output: Long getTeacherId() { return teacher != null ? teacher.getId() : null; } public void
 */
    public Long getTeacherId() { return teacher != null ? teacher.getId() : null; }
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
 * Purpose: Gets the requested value.
 * Inputs: ) { return title; } public void setTitle(String title) { this.title = title; } public LocalDateTime getScheduledTime() { return scheduledTime; } public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; } public Integer getDurationMinutes() { return durationMinutes; } public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; } public String getMeetingLink() { return meetingLink; } public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; } public Boolean getAllowRecording() { return allowRecording; } public void setAllowRecording(Boolean allowRecording) { this.allowRecording = allowRecording; } public LiveClassStatus getStatus() { return status; } public void setStatus(LiveClassStatus status) { this.status = status; } public Boolean getIsLive(
 * Output: String getTitle() { return title; } public void setTitle(String title) { this.title = title; } public LocalDateTime getScheduledTime() { return scheduledTime; } public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; } public Integer getDurationMinutes() { return durationMinutes; } public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; } public String getMeetingLink() { return meetingLink; } public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; } public Boolean getAllowRecording() { return allowRecording; } public void setAllowRecording(Boolean allowRecording) { this.allowRecording = allowRecording; } public LiveClassStatus getStatus() { return status; } public void setStatus(LiveClassStatus status) { this.status = status; } public Boolean
 */
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    public Boolean getAllowRecording() { return allowRecording; }
    public void setAllowRecording(Boolean allowRecording) { this.allowRecording = allowRecording; }

    public LiveClassStatus getStatus() { return status; }
    public void setStatus(LiveClassStatus status) { this.status = status; }

    public Boolean getIsLive() {
        if (isLive != null) {
            return isLive;
        }
        return status == LiveClassStatus.ONGOING;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Boolean live) { isLive = live; } public String getRecordingUrl() { return recordingUrl; } public void setRecordingUrl(String recordingUrl) { this.recordingUrl = recordingUrl; } public Integer getRecordingDurationMinutes() { return recordingDurationMinutes; } public void setRecordingDurationMinutes(Integer recordingDurationMinutes
 * Output: void setIsLive(Boolean live) { isLive = live; } public String getRecordingUrl() { return recordingUrl; } public void setRecordingUrl(String recordingUrl) { this.recordingUrl = recordingUrl; } public Integer getRecordingDurationMinutes() { return recordingDurationMinutes; } public void
 */
    public void setIsLive(Boolean live) { isLive = live; }

    public String getRecordingUrl() { return recordingUrl; }
    public void setRecordingUrl(String recordingUrl) { this.recordingUrl = recordingUrl; }

    public Integer getRecordingDurationMinutes() { return recordingDurationMinutes; }
    public void setRecordingDurationMinutes(Integer recordingDurationMinutes) {
        this.recordingDurationMinutes = recordingDurationMinutes;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: ) { return totalAttended; } public void setTotalAttended(Integer totalAttended) { this.totalAttended = totalAttended; } public BigDecimal getAttendancePercentage() { return attendancePercentage; } public void setAttendancePercentage(BigDecimal attendancePercentage
 * Output: Integer getTotalAttended() { return totalAttended; } public void setTotalAttended(Integer totalAttended) { this.totalAttended = totalAttended; } public BigDecimal getAttendancePercentage() { return attendancePercentage; } public void
 */
    public Integer getTotalAttended() { return totalAttended; }
    public void setTotalAttended(Integer totalAttended) { this.totalAttended = totalAttended; }

    public BigDecimal getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(BigDecimal attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}

