package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.CourseBundle;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseBundleRepository extends JpaRepository<CourseBundle, Long> {
    @Query("""
    SELECT cb
    FROM CourseBundle cb
    JOIN FETCH cb.includedCourse
    WHERE cb.bundleCourse.id = :bundleCourseId
""")
    List<CourseBundle> findByBundleCourseIdWithCourse(@Param("bundleCourseId") Long bundleCourseId);
    List<CourseBundle> findByBundleCourse_Id(Long bundleCourseId);
    List<CourseBundle> findByBundleCourse(Course course);
    void deleteByBundleCourse(Course course);
    @Query("SELECT cb.includedCourse.id FROM CourseBundle cb WHERE cb.bundleCourse.id = :bundleCourseId")
    List<Long> findIncludedCourseIdsByBundleCourseId(@Param("bundleCourseId") Long bundleCourseId);

}