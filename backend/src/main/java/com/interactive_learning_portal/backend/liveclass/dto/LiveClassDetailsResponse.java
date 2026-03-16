package com.interactive_learning_portal.backend.liveclass.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LiveClassDetailsResponse {

    private LiveClassSummaryResponse summary;
    private String title;
    private Long subjectId;
    private String subjectName;
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
    private Integer recordingDurationMinutes;
    private long totalAttendance;
    private long presentCount;
    private long leftCount;
    private long absentCount;
    private long recordingCount;
    private Integer totalAttended;
    private BigDecimal attendancePercentage;

    public LiveClassSummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(LiveClassSummaryResponse summary) {
        this.summary = summary;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public Integer getRecordingDurationMinutes() { return recordingDurationMinutes; }
    public void setRecordingDurationMinutes(Integer recordingDurationMinutes) {
        this.recordingDurationMinutes = recordingDurationMinutes;
    }

    public long getTotalAttendance() {
        return totalAttendance;
    }

    public void setTotalAttendance(long totalAttendance) {
        this.totalAttendance = totalAttendance;
    }

    public long getPresentCount() {
        return presentCount;
    }

    public void setPresentCount(long presentCount) {
        this.presentCount = presentCount;
    }

    public long getLeftCount() {
        return leftCount;
    }

    public void setLeftCount(long leftCount) {
        this.leftCount = leftCount;
    }

    public long getAbsentCount() {
        return absentCount;
    }

    public void setAbsentCount(long absentCount) {
        this.absentCount = absentCount;
    }

    public long getRecordingCount() {
        return recordingCount;
    }

    public void setRecordingCount(long recordingCount) {
        this.recordingCount = recordingCount;
    }

    public Integer getTotalAttended() {
        return totalAttended;
    }

    public void setTotalAttended(Integer totalAttended) {
        this.totalAttended = totalAttended;
    }

    public BigDecimal getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(BigDecimal attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}

