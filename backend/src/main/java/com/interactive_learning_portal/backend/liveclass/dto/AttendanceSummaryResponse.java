package com.interactive_learning_portal.backend.liveclass.dto;

public class AttendanceSummaryResponse {

    private Long studentId;
    private Long presentCount;
    private Long absentCount;
    private Long totalClasses;
    private Double attendanceRate;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getPresentCount() { return presentCount; }
    public void setPresentCount(Long presentCount) { this.presentCount = presentCount; }

    public Long getAbsentCount() { return absentCount; }
    public void setAbsentCount(Long absentCount) { this.absentCount = absentCount; }

    public Long getTotalClasses() { return totalClasses; }
    public void setTotalClasses(Long totalClasses) { this.totalClasses = totalClasses; }

    public Double getAttendanceRate() { return attendanceRate; }
    public void setAttendanceRate(Double attendanceRate) { this.attendanceRate = attendanceRate; }
}
