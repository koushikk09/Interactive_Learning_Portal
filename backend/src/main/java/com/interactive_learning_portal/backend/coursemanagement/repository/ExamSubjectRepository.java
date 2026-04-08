package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExamSubjectRepository extends JpaRepository<ExamSubjects, Long> {

    List<ExamSubjects> findByExamId(Long examId);

    @Query("SELECT es.subject FROM ExamSubjects es WHERE es.exam.id = :examId")
    List<Subject> findSubjectsByExamId(@Param("examId") Long examId);

    boolean existsByExamIdAndSubjectId(Long examId, Long subjectId);
}
