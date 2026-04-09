package com.interactive_learning_portal.backend.liveclass.dto;

import java.util.Map;

public class LiveClassLookupResponse {
    private Map<Long, String> courseNames;
    private Map<Long, String> subjectNames;
    private Map<Long, String> userNames;

    public Map<Long, String> getCourseNames() {
        return courseNames;
    }

    public void setCourseNames(Map<Long, String> courseNames) {
        this.courseNames = courseNames;
    }

    public Map<Long, String> getSubjectNames() {
        return subjectNames;
    }

    public void setSubjectNames(Map<Long, String> subjectNames) {
        this.subjectNames = subjectNames;
    }

    public Map<Long, String> getUserNames() {
        return userNames;
    }

    public void setUserNames(Map<Long, String> userNames) {
        this.userNames = userNames;
    }
}
