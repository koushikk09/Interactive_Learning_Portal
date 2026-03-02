package com.interactive_learning_portal.backend.liveclass.dto;

public class AttendanceReportResponse {

    private Long liveClassId;
    private long totalStudents;
    private long present;
    private long left;
    private long absent;

    // ðŸ”¹ Default constructor (Required for JSON serialization)
    public AttendanceReportResponse() {
    }

    // ðŸ”¹ All-args constructor
    public AttendanceReportResponse(Long liveClassId,
                                    long totalStudents,
                                    long present,
                                    long left,
                                    long absent) {
        this.liveClassId = liveClassId;
        this.totalStudents = totalStudents;
        this.present = present;
        this.left = left;
        this.absent = absent;
    }

    // ðŸ”¹ Getters and Setters
    public Long getLiveClassId() {
        return liveClassId;
    }

    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getPresent() {
        return present;
    }

    public void setPresent(long present) {
        this.present = present;
    }

    public long getLeft() {
        return left;
    }

    public void setLeft(long left) {
        this.left = left;
    }

    public long getAbsent() {
        return absent;
    }

    public void setAbsent(long absent) {
        this.absent = absent;
    }
}

