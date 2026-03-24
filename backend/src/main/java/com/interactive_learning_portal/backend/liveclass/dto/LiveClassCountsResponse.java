/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

// Feature: Liveclass module component
public class LiveClassCountsResponse {

// Section: Fields and dependencies

    private Long liveClassId;
    private long pollCount;
    private long quizCount;
    private long activeQuizCount;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: ) {} public LiveClassCountsResponse(Long liveClassId, long pollCount, long quizCount, long activeQuizCount
 * Output: Instance of class
 */
    public LiveClassCountsResponse() {}

    public LiveClassCountsResponse(Long liveClassId, long pollCount, long quizCount, long activeQuizCount) {
        this.liveClassId = liveClassId;
        this.pollCount = pollCount;
        this.quizCount = quizCount;
        this.activeQuizCount = activeQuizCount;
    }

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
}

