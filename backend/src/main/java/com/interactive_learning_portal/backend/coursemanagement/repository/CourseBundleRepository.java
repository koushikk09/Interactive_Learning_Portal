package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.CourseBundle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseBundleRepository extends JpaRepository<CourseBundle, Long> {

    List<CourseBundle> findByBundleCourseId(Long bundleCourseId);
}