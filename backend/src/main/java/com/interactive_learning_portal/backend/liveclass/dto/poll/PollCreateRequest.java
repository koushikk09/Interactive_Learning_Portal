package com.interactive_learning_portal.backend.liveclass.dto.poll;

import java.util.List;

public class PollCreateRequest {
    private Long liveClassId;
    private String question;
    private List<String> options;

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
}

