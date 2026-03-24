/**
 * Author: B Tejaswini
 * Description: Request payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

// Feature: Liveclass module component
public class CreateQuizRequest {

// Section: Fields and dependencies

    @NotNull
    @Positive
    private Long classId;

    @NotNull
    @Positive
    private Long teacherId;

    @NotBlank
    private String title;

    @PositiveOrZero
    private Integer totalMarks;

    @NotNull
    @Positive
    private Integer durationMinutes;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getClassId() {
        return classId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long classId
 * Output: void
 */
    public void setClassId(Long classId) {
        this.classId = classId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getTeacherId() {
        return teacherId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long teacherId
 * Output: void
 */
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getTitle() {
        return title;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String title
 * Output: void
 */
    public void setTitle(String title) {
        this.title = title;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getTotalMarks() {
        return totalMarks;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer totalMarks
 * Output: void
 */
    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getDurationMinutes() {
        return durationMinutes;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer durationMinutes
 * Output: void
 */
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}


