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
 * Purpose: Gets title.
 * Inputs: None
 * Output: String
 */
    public String getTitle() {
        return title;
    }

/**
 * Purpose: Sets title.
 * Inputs: String title
 * Output: void
 */
    public void setTitle(String title) {
        this.title = title;
    }

/**
 * Purpose: Gets course id.
 * Inputs: None
 * Output: Long
 */
    public Long getCourseId() {
        return courseId;
    }

/**
 * Purpose: Sets course id.
 * Inputs: Long courseId
 * Output: void
 */
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

/**
 * Purpose: Gets subject id.
 * Inputs: None
 * Output: Long
 */
    public Long getSubjectId() {
        return subjectId;
    }

/**
 * Purpose: Sets subject id.
 * Inputs: Long subjectId
 * Output: void
 */
    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

/**
 * Purpose: Gets teacher id.
 * Inputs: None
 * Output: Long
 */
    public Long getTeacherId() {
        return teacherId;
    }

/**
 * Purpose: Sets teacher id.
 * Inputs: Long teacherId
 * Output: void
 */
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

/**
 * Purpose: Gets status.
 * Inputs: None
 * Output: LiveClassStatus
 */
    public LiveClassStatus getStatus() {
        return status;
    }

/**
 * Purpose: Sets status.
 * Inputs: LiveClassStatus status
 * Output: void
 */
    public void setStatus(LiveClassStatus status) {
        this.status = status;
    }

/**
 * Purpose: Gets scheduled time.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

/**
 * Purpose: Sets scheduled time.
 * Inputs: LocalDateTime scheduledTime
 * Output: void
 */
    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

/**
 * Purpose: Gets duration minutes.
 * Inputs: None
 * Output: Integer
 */
    public Integer getDurationMinutes() {
        return durationMinutes;
    }

/**
 * Purpose: Sets duration minutes.
 * Inputs: Integer durationMinutes
 * Output: void
 */
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

/**
 * Purpose: Gets is live.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getIsLive() {
        return isLive;
    }

/**
 * Purpose: Sets is live.
 * Inputs: Boolean live
 * Output: void
 */
    public void setIsLive(Boolean live) {
        isLive = live;
    }

/**
 * Purpose: Gets poll count.
 * Inputs: None
 * Output: long
 */
    public long getPollCount() {
        return pollCount;
    }

/**
 * Purpose: Sets poll count.
 * Inputs: long pollCount
 * Output: void
 */
    public void setPollCount(long pollCount) {
        this.pollCount = pollCount;
    }

/**
 * Purpose: Gets quiz count.
 * Inputs: None
 * Output: long
 */
    public long getQuizCount() {
        return quizCount;
    }

/**
 * Purpose: Sets quiz count.
 * Inputs: long quizCount
 * Output: void
 */
    public void setQuizCount(long quizCount) {
        this.quizCount = quizCount;
    }

/**
 * Purpose: Gets active quiz count.
 * Inputs: None
 * Output: long
 */
    public long getActiveQuizCount() {
        return activeQuizCount;
    }

/**
 * Purpose: Sets active quiz count.
 * Inputs: long activeQuizCount
 * Output: void
 */
    public void setActiveQuizCount(long activeQuizCount) {
        this.activeQuizCount = activeQuizCount;
    }

/**
 * Purpose: Gets started minutes ago.
 * Inputs: None
 * Output: Long
 */
    public Long getStartedMinutesAgo() {
        return startedMinutesAgo;
    }

/**
 * Purpose: Sets started minutes ago.
 * Inputs: Long startedMinutesAgo
 * Output: void
 */
    public void setStartedMinutesAgo(Long startedMinutesAgo) {
        this.startedMinutesAgo = startedMinutesAgo;
    }
}

