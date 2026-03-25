/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

import java.util.List;

// Feature: Liveclass module component
public class LiveClassLookupResponse {

// Section: Fields and dependencies

    private List<LookupItem> teachers;
    private List<LookupItem> courses;
    private List<LookupItem> subjects;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: List<LookupItem> teachers, List<LookupItem> courses, List<LookupItem> subjects
 * Output: Instance of class
 */
    public LiveClassLookupResponse(List<LookupItem> teachers,
                                   List<LookupItem> courses,
                                   List<LookupItem> subjects) {
        this.teachers = teachers;
        this.courses = courses;
        this.subjects = subjects;
    }

/**
 * Purpose: Gets teachers.
 * Inputs: None
 * Output: List<LookupItem>
 */
    public List<LookupItem> getTeachers() {
        return teachers;
    }

/**
 * Purpose: Gets courses.
 * Inputs: None
 * Output: List<LookupItem>
 */
    public List<LookupItem> getCourses() {
        return courses;
    }

/**
 * Purpose: Gets subjects.
 * Inputs: None
 * Output: List<LookupItem>
 */
    public List<LookupItem> getSubjects() {
        return subjects;
    }

/**
 * Purpose: Looks up item.
 * Inputs: Long id, String name
 * Output: record
 */
    public record LookupItem(Long id, String name) {}
}
