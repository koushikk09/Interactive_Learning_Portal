package com.interactive_learning_portal.backend.liveclass.dto.poll;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PollResponse {
    private Long id;
    private Long liveClassId;
    private String question;
    private List<String> options;
    private Map<String, Long> votes;
    private Boolean active;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getLiveClassId() {
        return liveClassId;
    }

    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public Map<String, Long> getVotes() {
        return votes;
    }

    public void setVotes(Map<String, Long> votes) {
        this.votes = votes;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

