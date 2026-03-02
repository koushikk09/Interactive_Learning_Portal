package com.interactive_learning_portal.backend.liveclass.dto;

public class LiveClassCountsResponse {

    private Long liveClassId;
    private long pollCount;
    private long quizCount;
    private long activeQuizCount;

    public LiveClassCountsResponse() {}

    public LiveClassCountsResponse(Long liveClassId, long pollCount, long quizCount, long activeQuizCount) {
        this.liveClassId = liveClassId;
        this.pollCount = pollCount;
        this.quizCount = quizCount;
        this.activeQuizCount = activeQuizCount;
    }

    public Long getLiveClassId() {
        return liveClassId;
    }

    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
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
}

