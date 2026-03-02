package com.interactive_learning_portal.backend.liveclass.dto;

import java.math.BigDecimal;

public class LiveClassDetailsResponse {

    private LiveClassSummaryResponse summary;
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

