/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Feature: Liveclass module component
public class LiveClassDetailsResponse {

// Section: Fields and dependencies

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

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LiveClassSummaryResponse
 */
    public LiveClassSummaryResponse getSummary() {
        return summary;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LiveClassSummaryResponse summary
 * Output: void
 */
    public void setSummary(LiveClassSummaryResponse summary) {
        this.summary = summary;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: ) { return title; } public void setTitle(String title) { this.title = title; } public Long getSubjectId() { return subjectId; } public void setSubjectId(Long subjectId) { this.subjectId = subjectId; } public String getSubjectName() { return subjectName; } public void setSubjectName(String subjectName) { this.subjectName = subjectName; } public LocalDateTime getScheduledTime() { return scheduledTime; } public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; } public Integer getDurationMinutes() { return durationMinutes; } public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; } public Integer getRecordingDurationMinutes() { return recordingDurationMinutes; } public void setRecordingDurationMinutes(Integer recordingDurationMinutes
 * Output: String getTitle() { return title; } public void setTitle(String title) { this.title = title; } public Long getSubjectId() { return subjectId; } public void setSubjectId(Long subjectId) { this.subjectId = subjectId; } public String getSubjectName() { return subjectName; } public void setSubjectName(String subjectName) { this.subjectName = subjectName; } public LocalDateTime getScheduledTime() { return scheduledTime; } public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; } public Integer getDurationMinutes() { return durationMinutes; } public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; } public Integer getRecordingDurationMinutes() { return recordingDurationMinutes; } public void
 */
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

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getTotalAttendance() {
        return totalAttendance;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long totalAttendance
 * Output: void
 */
    public void setTotalAttendance(long totalAttendance) {
        this.totalAttendance = totalAttendance;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getPresentCount() {
        return presentCount;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long presentCount
 * Output: void
 */
    public void setPresentCount(long presentCount) {
        this.presentCount = presentCount;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getLeftCount() {
        return leftCount;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long leftCount
 * Output: void
 */
    public void setLeftCount(long leftCount) {
        this.leftCount = leftCount;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getAbsentCount() {
        return absentCount;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long absentCount
 * Output: void
 */
    public void setAbsentCount(long absentCount) {
        this.absentCount = absentCount;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getRecordingCount() {
        return recordingCount;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long recordingCount
 * Output: void
 */
    public void setRecordingCount(long recordingCount) {
        this.recordingCount = recordingCount;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getTotalAttended() {
        return totalAttended;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer totalAttended
 * Output: void
 */
    public void setTotalAttended(Integer totalAttended) {
        this.totalAttended = totalAttended;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: BigDecimal
 */
    public BigDecimal getAttendancePercentage() {
        return attendancePercentage;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: BigDecimal attendancePercentage
 * Output: void
 */
    public void setAttendancePercentage(BigDecimal attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}

