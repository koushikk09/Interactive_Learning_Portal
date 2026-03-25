/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

// Feature: Liveclass module component
public class AttendanceReportResponse {

// Section: Fields and dependencies

    private Long liveClassId;
    private long totalStudents;
    private long present;
    private long left;
    private long absent;

    // ðŸ”¹ Default constructor (Required for JSON serialization)
/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: None
 * Output: Instance of class
 */
    public AttendanceReportResponse() {
    }

    // ðŸ”¹ All-args constructor
/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: Long liveClassId, long totalStudents, long present, long left, long absent
 * Output: Instance of class
 */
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
/**
 * Purpose: Gets live class id.
 * Inputs: None
 * Output: Long
 */
    public Long getLiveClassId() {
        return liveClassId;
    }

/**
 * Purpose: Sets live class id.
 * Inputs: Long liveClassId
 * Output: void
 */
    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

/**
 * Purpose: Gets total students.
 * Inputs: None
 * Output: long
 */
    public long getTotalStudents() {
        return totalStudents;
    }

/**
 * Purpose: Sets total students.
 * Inputs: long totalStudents
 * Output: void
 */
    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

/**
 * Purpose: Gets present.
 * Inputs: None
 * Output: long
 */
    public long getPresent() {
        return present;
    }

/**
 * Purpose: Sets present.
 * Inputs: long present
 * Output: void
 */
    public void setPresent(long present) {
        this.present = present;
    }

/**
 * Purpose: Gets left.
 * Inputs: None
 * Output: long
 */
    public long getLeft() {
        return left;
    }

/**
 * Purpose: Sets left.
 * Inputs: long left
 * Output: void
 */
    public void setLeft(long left) {
        this.left = left;
    }

/**
 * Purpose: Gets absent.
 * Inputs: None
 * Output: long
 */
    public long getAbsent() {
        return absent;
    }

/**
 * Purpose: Sets absent.
 * Inputs: long absent
 * Output: void
 */
    public void setAbsent(long absent) {
        this.absent = absent;
    }
}

