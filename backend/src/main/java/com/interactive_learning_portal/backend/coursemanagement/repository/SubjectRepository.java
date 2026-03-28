package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findByExamId(Long examId);
    List<Subject> findByName(String name);
    @Query("SELECT s.id FROM Subject s WHERE s.name = :name")
    List<Long> findIdsByName(@Param("name") String name);
}