/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import com.interactive_learning_portal.backend.testgeneration.dto.SmeStudentTestSummaryView;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeTest;
import com.interactive_learning_portal.backend.testgeneration.enums.SmeTestStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SmeTestRepository extends JpaRepository<SmeTest, Long> {

    Optional<SmeTest> findByIdAndDeletedAtIsNull(Long id);

    Optional<SmeTest> findByIdAndDeletedAtIsNullAndCreatedBy(Long id, Long createdBy);

    List<SmeTest> findByDeletedAtIsNull();

    Page<SmeTest> findByDeletedAtIsNullAndCreatedBy(Long createdBy, Pageable pageable);

    @Query("""
            select new com.interactive_learning_portal.backend.testgeneration.dto.SmeStudentTestSummaryView(
                t.id,
                t.title,
                t.examCode,
                t.status,
                t.durationMinutes,
                t.startAt,
                t.endAt,
                t.timezone
            )
            from SmeTest t
            where t.deletedAt is null
              and t.status in :statuses
            order by coalesce(t.startAt, t.createdAt) asc, t.id asc
            """)
    List<SmeStudentTestSummaryView> findStudentVisibleTests(@Param("statuses") List<SmeTestStatus> statuses);

    @Query("""
            select new com.interactive_learning_portal.backend.testgeneration.dto.SmeStudentTestSummaryView(
                t.id,
                t.title,
                t.examCode,
                t.status,
                t.durationMinutes,
                t.startAt,
                t.endAt,
                t.timezone
            )
            from SmeTest t
            where t.deletedAt is null
              and t.id = :testId
              and t.status in :statuses
            """)
    Optional<SmeStudentTestSummaryView> findStudentVisibleTestById(@Param("testId") Long testId,
                                                                   @Param("statuses") List<SmeTestStatus> statuses);

    Page<SmeTest> findByDeletedAtIsNull(Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndStatus(SmeTestStatus status, Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndCreatedByAndStatus(
            Long createdBy,
            SmeTestStatus status,
            Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndExamCodeIgnoreCase(String examCode, Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndCreatedByAndExamCodeIgnoreCase(
            Long createdBy,
            String examCode,
            Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndStatusAndExamCodeIgnoreCase(
            SmeTestStatus status,
            String examCode,
            Pageable pageable
    );

    Page<SmeTest> findByDeletedAtIsNullAndCreatedByAndStatusAndExamCodeIgnoreCase(
            Long createdBy,
            SmeTestStatus status,
            String examCode,
            Pageable pageable);

    long countByDeletedAtIsNullAndCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
