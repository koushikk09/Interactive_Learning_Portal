package com.interactive_learning_portal.backend.liveclass.dto;

import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import java.time.LocalDateTime;

public class LiveClassSummaryResponse {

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

    public Long getLiveClassId() {
        return liveClassId;
    }

    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public LiveClassStatus getStatus() {
        return status;
    }

    public void setStatus(LiveClassStatus status) {
        this.status = status;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Boolean getIsLive() {
        return isLive;
    }

    public void setIsLive(Boolean live) {
        isLive = live;
    }

    public long getPollCount() {
        return pollCount;
    }

    public void setPollCount(long pollCount) {
        this.pollCount = pollCount;
    }

    public long getQuizCount() {
        return quizCount;
    }

    public void setQuizCount(long quizCount) {
        this.quizCount = quizCount;
    }

    public long getActiveQuizCount() {
        return activeQuizCount;
    }

    public void setActiveQuizCount(long activeQuizCount) {
        this.activeQuizCount = activeQuizCount;
    }

    public Long getStartedMinutesAgo() {
        return startedMinutesAgo;
    }

    public void setStartedMinutesAgo(Long startedMinutesAgo) {
        this.startedMinutesAgo = startedMinutesAgo;
    }
}

