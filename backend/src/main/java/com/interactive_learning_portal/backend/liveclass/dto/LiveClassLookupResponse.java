package com.interactive_learning_portal.backend.liveclass.dto;

import java.util.List;

public class LiveClassLookupResponse {

    private List<LookupItem> teachers;
    private List<LookupItem> courses;
    private List<LookupItem> subjects;

    public LiveClassLookupResponse(List<LookupItem> teachers,
                                   List<LookupItem> courses,
                                   List<LookupItem> subjects) {
        this.teachers = teachers;
        this.courses = courses;
        this.subjects = subjects;
    }

    public List<LookupItem> getTeachers() {
        return teachers;
    }

    public List<LookupItem> getCourses() {
        return courses;
    }

    public List<LookupItem> getSubjects() {
        return subjects;
    }

    public record LookupItem(Long id, String name) {}
}
