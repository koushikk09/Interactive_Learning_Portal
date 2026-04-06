package com.interactive_learning_portal.backend.liveclass.dto;

import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;

public class AttendanceRequest {

    private Long liveClassId;
    private Long studentId;
    private AttendanceStatus status;

    public Long getLiveClassId() {
        return liveClassId;
    }

    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}

