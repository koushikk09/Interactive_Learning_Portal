/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

// Feature: Liveclass module component
public class AttendanceSummaryResponse {

// Section: Fields and dependencies

    private Long studentId;
    private Long presentCount;
    private Long absentCount;
    private Long totalClasses;
    private Double attendanceRate;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() { return studentId; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) { this.studentId = studentId; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getPresentCount() { return presentCount; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long presentCount
 * Output: void
 */
    public void setPresentCount(Long presentCount) { this.presentCount = presentCount; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getAbsentCount() { return absentCount; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long absentCount
 * Output: void
 */
    public void setAbsentCount(Long absentCount) { this.absentCount = absentCount; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getTotalClasses() { return totalClasses; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long totalClasses
 * Output: void
 */
    public void setTotalClasses(Long totalClasses) { this.totalClasses = totalClasses; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Double
 */
    public Double getAttendanceRate() { return attendanceRate; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Double attendanceRate
 * Output: void
 */
    public void setAttendanceRate(Double attendanceRate) { this.attendanceRate = attendanceRate; }
}
