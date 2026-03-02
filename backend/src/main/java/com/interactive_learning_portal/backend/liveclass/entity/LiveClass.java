package com.interactive_learning_portal.backend.liveclass.entity;

import com.interactive_learning_portal.backend.liveclass.converter.LiveClassStatusConverter;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.util.MultiFormatLocalDateTimeDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Convert;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "live_classes")
public class LiveClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }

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

    public void setIsLive(Boolean live) { isLive = live; }

    public String getRecordingUrl() { return recordingUrl; }
    public void setRecordingUrl(String recordingUrl) { this.recordingUrl = recordingUrl; }

    public Integer getRecordingDurationMinutes() { return recordingDurationMinutes; }
    public void setRecordingDurationMinutes(Integer recordingDurationMinutes) {
        this.recordingDurationMinutes = recordingDurationMinutes;
    }

    public Integer getTotalAttended() { return totalAttended; }
    public void setTotalAttended(Integer totalAttended) { this.totalAttended = totalAttended; }

    public BigDecimal getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(BigDecimal attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}

