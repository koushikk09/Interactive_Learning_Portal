package com.interactive_learning_portal.backend.liveclass.dto.poll;

public class PollVoteRequest {
    private Long studentId;
    private String option;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getOption() {
        return option;
    }

    public void setOption(String option) {
        this.option = option;
    }
}

