package com.interactive_learning_portal.backend.liveclass.dto;

import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;

public class LiveClassStatusResponse {

    private Long classId;
    private LiveClassStatus status;
    private String message;

    public LiveClassStatusResponse(Long classId, LiveClassStatus status, String message) {
        this.classId = classId;
        this.status = status;
        this.message = message;
    }

    public Long getClassId() {
        return classId;
    }

    public LiveClassStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}

