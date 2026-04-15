package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ExamSubjectRepository extends JpaRepository<ExamSubjects, Long> {

    List<ExamSubjects> findByExamId(Long examId);

    @Query("SELECT es.subject FROM ExamSubjects es WHERE es.exam.id = :examId")
    List<Subject> findSubjectsByExamId(@Param("examId") Long examId);

    @Query("""
           SELECT DISTINCT es.exam
           FROM ExamSubjects es
           WHERE es.subject.id IN :subjectIds
           ORDER BY es.exam.name
           """)
    List<Exam> findDistinctExamsBySubjectIds(@Param("subjectIds") Collection<Long> subjectIds);

    @Query("""
           SELECT DISTINCT es.subject
           FROM ExamSubjects es
           WHERE es.exam.id = :examId
             AND es.subject.id IN :subjectIds
           ORDER BY es.subject.name
           """)
    List<Subject> findSubjectsByExamIdAndSubjectIds(@Param("examId") Long examId,
                                                    @Param("subjectIds") Collection<Long> subjectIds);

    boolean existsByExamIdAndSubjectId(Long examId, Long subjectId);

    Optional<ExamSubjects> findByExamIdAndSubjectId(Long examId, Long subjectId);
}
