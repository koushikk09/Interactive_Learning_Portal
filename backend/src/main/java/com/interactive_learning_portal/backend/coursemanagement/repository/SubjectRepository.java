package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    @Query("""
       SELECT s FROM Subject s
       WHERE s.id IN (
           SELECT MIN(s2.id)
           FROM Subject s2
           GROUP BY s2.name
       )
       """)
    List<Subject> findDistinctSubjectsByName();
}