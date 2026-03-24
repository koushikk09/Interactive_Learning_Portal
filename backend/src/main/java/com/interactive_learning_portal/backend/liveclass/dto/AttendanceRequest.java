/**
 * Author: B Tejaswini
 * Description: Request payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;

// Feature: Liveclass module component
public class AttendanceRequest {

// Section: Fields and dependencies

    private Long liveClassId;
    private Long studentId;
    private AttendanceStatus status;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getLiveClassId() {
        return liveClassId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long liveClassId
 * Output: void
 */
    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() {
        return studentId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: AttendanceStatus
 */
    public AttendanceStatus getStatus() {
        return status;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: AttendanceStatus status
 * Output: void
 */
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
