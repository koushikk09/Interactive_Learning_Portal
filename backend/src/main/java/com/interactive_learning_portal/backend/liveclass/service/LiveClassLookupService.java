package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class LiveClassLookupService {

    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    public LiveClassLookupService(CourseRepository courseRepository,
                                  SubjectRepository subjectRepository,
                                  UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    public LiveClassLookupResponse buildLookup(List<Long> courseIds,
                                               List<Long> subjectIds,
                                               List<Long> userIds) {
        LiveClassLookupResponse response = new LiveClassLookupResponse();
        response.setCourseNames(mapCourses(courseIds));
        response.setSubjectNames(mapSubjects(subjectIds));
        response.setUserNames(mapUsers(userIds));
        return response;
    }

    private Map<Long, String> mapCourses(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Course> courses = courseRepository.findAllById(ids);
        Map<Long, String> map = new LinkedHashMap<>();
        for (Course course : courses) {
            if (course.getId() != null) {
                map.put(course.getId(), course.getTitle());
            }
        }
        return map;
    }

    private Map<Long, String> mapSubjects(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Subject> subjects = subjectRepository.findAllById(ids);
        Map<Long, String> map = new LinkedHashMap<>();
        for (Subject subject : subjects) {
            if (subject.getId() != null) {
                map.put(subject.getId(), subject.getName());
            }
        }
        return map;
    }

    private Map<Long, String> mapUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<User> users = userRepository.findAllById(ids);
        Map<Long, String> map = new LinkedHashMap<>();
        for (User user : users) {
            if (user.getId() != null) {
                map.put(user.getId(), user.getFullName());
            }
        }
        return map;
    }
}
