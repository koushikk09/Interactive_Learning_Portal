/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;

// Feature: Liveclass module component
public class LiveClassStatusResponse {

// Section: Fields and dependencies

    private Long classId;
    private LiveClassStatus status;
    private String message;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: Long classId, LiveClassStatus status, String message
 * Output: Instance of class
 */
    public LiveClassStatusResponse(Long classId, LiveClassStatus status, String message) {
        this.classId = classId;
        this.status = status;
        this.message = message;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getClassId() {
        return classId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LiveClassStatus
 */
    public LiveClassStatus getStatus() {
        return status;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getMessage() {
        return message;
    }
}

