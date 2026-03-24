/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import java.time.LocalDateTime;

// Feature: Liveclass module component
public class LiveClassSummaryResponse {

// Section: Fields and dependencies

    private Long liveClassId;
    private String title;
    private Long courseId;
    private Long subjectId;
    private Long teacherId;
    private LiveClassStatus status;
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
    private Boolean isLive;
    private long pollCount;
    private long quizCount;
    private long activeQuizCount;
    private Long startedMinutesAgo;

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
 * Output: Long
 */
    public Long getCourseId() {
        return courseId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long courseId
 * Output: void
 */
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getSubjectId() {
        return subjectId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long subjectId
 * Output: void
 */
    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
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
 * Output: LiveClassStatus
 */
    public LiveClassStatus getStatus() {
        return status;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LiveClassStatus status
 * Output: void
 */
    public void setStatus(LiveClassStatus status) {
        this.status = status;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LocalDateTime scheduledTime
 * Output: void
 */
    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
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

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getIsLive() {
        return isLive;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Boolean live
 * Output: void
 */
    public void setIsLive(Boolean live) {
        isLive = live;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getPollCount() {
        return pollCount;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long pollCount
 * Output: void
 */
    public void setPollCount(long pollCount) {
        this.pollCount = pollCount;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getQuizCount() {
        return quizCount;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long quizCount
 * Output: void
 */
    public void setQuizCount(long quizCount) {
        this.quizCount = quizCount;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: long
 */
    public long getActiveQuizCount() {
        return activeQuizCount;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: long activeQuizCount
 * Output: void
 */
    public void setActiveQuizCount(long activeQuizCount) {
        this.activeQuizCount = activeQuizCount;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getStartedMinutesAgo() {
        return startedMinutesAgo;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long startedMinutesAgo
 * Output: void
 */
    public void setStartedMinutesAgo(Long startedMinutesAgo) {
        this.startedMinutesAgo = startedMinutesAgo;
    }
}

