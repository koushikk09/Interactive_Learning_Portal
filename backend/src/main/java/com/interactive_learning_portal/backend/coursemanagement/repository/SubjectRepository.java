package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    //List<Subject> findByExamId(Long examId);

    List<Subject> findByName(String name);
    // Optional: for better dropdown UX
    List<Subject> findAll();
}