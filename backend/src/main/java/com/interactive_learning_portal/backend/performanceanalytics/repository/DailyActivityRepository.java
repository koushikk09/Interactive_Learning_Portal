package com.interactive_learning_portal.backend.performanceanalytics.repository;

import com.interactive_learning_portal.backend.performanceanalytics.entity.DailyActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyActivityRepository extends JpaRepository<DailyActivity, Long> {

    // Used for streak check — find activity for a specific student+date
    Optional<DailyActivity> findByStudentIdAndActivityDate(Long studentId, LocalDate activityDate);

    // Used for streak calculation — get all activity dates for a student ordered DESC
    List<DailyActivity> findByStudentIdOrderByActivityDateDesc(Long studentId);

    // Used in admin dashboard — DAU (Daily Active Users)
    // Spring generates: SELECT COUNT(*) FROM daily_activity WHERE activity_date = ?
    Long countByActivityDate(LocalDate activityDate);

    // Used in admin dashboard — MAU (Monthly Active Users)
    // Counts distinct students active in a date range
    @Query(value =
            "SELECT COUNT(DISTINCT student_id) " +
                    "FROM daily_activity " +
                    "WHERE activity_date >= :startDate AND activity_date <= :endDate",
            nativeQuery = true)
    Long countDistinctStudentsByActivityDateBetween(LocalDate startDate, LocalDate endDate);

    // Used in admin dashboard — daily activity trend
    @Query(value =
            "SELECT activity_date, COUNT(DISTINCT student_id) as activeStudents " +
                    "FROM daily_activity " +
                    "WHERE activity_date >= :startDate " +
                    "GROUP BY activity_date " +
                    "ORDER BY activity_date ASC",
            nativeQuery = true)
    List<Object[]> getDailyActivityTrend(LocalDate startDate);
}