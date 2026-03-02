package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    @Query("SELECT DISTINCT s.name FROM Subject s")
    List<String> findDistinctSubjectNames();
}