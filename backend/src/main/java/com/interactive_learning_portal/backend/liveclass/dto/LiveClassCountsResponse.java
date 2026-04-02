package com.interactive_learning_portal.backend.liveclass.dto;

public class LiveClassCountsResponse {

    private Long liveClassId;
    private long pollCount;

    public LiveClassCountsResponse() {}

    public LiveClassCountsResponse(Long liveClassId, long pollCount) {
        this.liveClassId = liveClassId;
        this.pollCount = pollCount;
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

}

