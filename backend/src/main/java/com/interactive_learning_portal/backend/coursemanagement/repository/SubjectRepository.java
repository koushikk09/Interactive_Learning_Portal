package com.interactive_learning_portal.backend.coursemanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;


@Repository
public interface CourseSubjectRepository extends JpaRepository<Subject, Long> {

    @Query("SELECT DISTINCT s.name FROM Subject s")
    List<String> findDistinctSubjectNames();
}