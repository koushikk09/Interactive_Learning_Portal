package com.interactive_learning_portal.backend.performanceanalytics.service;

import com.interactive_learning_portal.backend.performanceanalytics.dto.response.*;
import com.interactive_learning_portal.backend.performanceanalytics.repository.*;
import com.interactive_learning_portal.backend.performanceanalytics.util.AnalyticsHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherAnalyticsServiceImpl implements TeacherAnalyticsService {

    private final TeacherAnalyticsRepository teacherAnalyticsRepository;
    private final AnalyticsHelper analyticsHelper;

    // -----------------------------------------------------------------------
    // 1. Overview KPIs
    // -----------------------------------------------------------------------
    @Override
    public TeacherOverviewResponse getOverview(Long teacherId) {

        long totalStudents          = teacherAnalyticsRepository.countDistinctStudentsByTeacher(teacherId);
        long studentsAddedThisMonth = teacherAnalyticsRepository.countNewStudentsThisMonth(teacherId);

        long liveClassesThisWeek   = teacherAnalyticsRepository.countLiveClassesThisWeek(teacherId);
        long liveClassesLastWeek   = teacherAnalyticsRepository.countLiveClassesLastWeek(teacherId);
        long liveClassesDelta      = liveClassesThisWeek - liveClassesLastWeek;

        long topicsCovered         = teacherAnalyticsRepository.countTopicsCovered(teacherId);
        long topicsThisMonth       = teacherAnalyticsRepository.countTopicsCoveredThisMonth(teacherId);

        long doubtsSolved          = teacherAnalyticsRepository.countDoubtsSolvedByTeacher(teacherId);
        long doubtsSolvedThisWeek  = teacherAnalyticsRepository.countDoubtsSolvedThisWeek(teacherId);

        long pendingDoubts         = teacherAnalyticsRepository.countPendingDoubtsByTeacher(teacherId);

        return TeacherOverviewResponse.builder()
                .totalStudents(totalStudents)
                .totalStudentsChangeThisMonth(studentsAddedThisMonth)
                .liveClassesThisWeek(liveClassesThisWeek)
                .liveClassesChangeThisWeek(liveClassesDelta)
                .topicsCovered(topicsCovered)
                .topicsChangeThisMonth(topicsThisMonth)
                .doubtsSolved(doubtsSolved)
                .doubtsSolvedChangeThisWeek(doubtsSolvedThisWeek)
                .pendingDoubts(pendingDoubts)
                .build();
    }

    // -----------------------------------------------------------------------
    // 2. Attendance per Live Class (last N classes)
    // -----------------------------------------------------------------------
    @Override
    public List<AttendancePerClassResponse> getAttendancePerClass(Long teacherId, int last) {

        List<Object[]> rows = teacherAnalyticsRepository.findAttendancePerClass(teacherId, last);

        // Compute max percentage across the window for the "95% Max" badge
        double maxPct = rows.stream()
                .mapToDouble(r -> toDouble(r[4]))
                .max()
                .orElse(0.0);

        return rows.stream().map(r -> AttendancePerClassResponse.builder()
                .label(analyticsHelper.weekLabel((LocalDateTime) r[1]))
                .scheduledAt((LocalDateTime) r[1])
                .title((String) r[2])
                .attended(toInt(r[3]))
                .totalEnrolled(toInt(r[4]))
                .attendancePercentage(analyticsHelper.percentage(toInt(r[3]), toInt(r[4])))
                .maxPercentage(maxPct)
                .build()
        ).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // 3. Upcoming Classes
    // -----------------------------------------------------------------------
    @Override
    public List<UpcomingClassResponse> getUpcomingClasses(Long teacherId) {

        List<Object[]> rows = teacherAnalyticsRepository.findUpcomingClasses(teacherId);

        return rows.stream().map(r -> UpcomingClassResponse.builder()
                .liveClassId(toLong(r[0]))
                .title((String) r[1])
                .subjectName((String) r[2])
                .scheduledAt((LocalDateTime) r[3])
                .scheduledLabel(analyticsHelper.scheduledLabel((LocalDateTime) r[3]))
                .enrolledStudents(toInt(r[4]))
                .build()
        ).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // 4. At-Risk Students
    // -----------------------------------------------------------------------
    @Override
    public List<AtRiskStudentResponse> getAtRiskStudents(Long teacherId, int threshold) {

        List<Object[]> rows = teacherAnalyticsRepository.findAtRiskStudents(teacherId, threshold);

        return rows.stream().map(r -> AtRiskStudentResponse.builder()
                .studentId(toLong(r[0]))
                .studentName((String) r[1])
                .avatarInitials(analyticsHelper.initials((String) r[1]))
                .avatarColor(analyticsHelper.avatarColor((String) r[1]))
                .averageScore(toDouble(r[2]))
                .testsAttempted(toInt(r[3]))
                .build()
        ).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // 5. Top Performers
    // -----------------------------------------------------------------------
    @Override
    public List<TopPerformerResponse> getTopPerformers(Long teacherId, int limit) {

        List<Object[]> rows = teacherAnalyticsRepository.findTopPerformers(teacherId, limit);
        int[] rank = {1};

        return rows.stream().map(r -> TopPerformerResponse.builder()
                .rank(rank[0]++)
                .studentId(toLong(r[0]))
                .studentName((String) r[1])
                .avatarInitials(analyticsHelper.initials((String) r[1]))
                .avatarColor(analyticsHelper.avatarColor((String) r[1]))
                .score(toDouble(r[2]))
                .build()
        ).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // 6. Weak Topics
    // -----------------------------------------------------------------------
    @Override
    public List<TopicPerformanceResponse> getWeakTopics(Long teacherId, int limit) {
        return mapTopics(teacherAnalyticsRepository.findWeakTopics(teacherId, limit));
    }

    // -----------------------------------------------------------------------
    // 7. Strong Topics
    // -----------------------------------------------------------------------
    @Override
    public List<TopicPerformanceResponse> getStrongTopics(Long teacherId, int limit) {
        return mapTopics(teacherAnalyticsRepository.findStrongTopics(teacherId, limit));
    }

    // -----------------------------------------------------------------------
    // 8. Subject Performance Trend (monthly)
    // -----------------------------------------------------------------------
    @Override
    public List<SubjectPerformanceTrendResponse> getSubjectPerformanceTrend(Long teacherId, Long subjectId) {

        List<Object[]> rows = teacherAnalyticsRepository.findSubjectPerformanceTrend(teacherId, subjectId);

        return rows.stream().map(r -> SubjectPerformanceTrendResponse.builder()
                .month(analyticsHelper.monthAbbr(toInt(r[0])))
                .year(toInt(r[1]))
                .averageScore(toDouble(r[2]))
                .testAttempts(toInt(r[3]))
                .build()
        ).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // 9. Pending Doubts
    // -----------------------------------------------------------------------
    @Override
    public List<PendingDoubtResponse> getPendingDoubts(Long teacherId, int limit) {

        List<Object[]> rows = teacherAnalyticsRepository.findPendingDoubts(teacherId, limit);

        return rows.stream().map(r -> PendingDoubtResponse.builder()
                .doubtId(toLong(r[0]))
                .studentId(toLong(r[1]))
                .studentName((String) r[2])
                .avatarInitials(analyticsHelper.initials((String) r[2]))
                .avatarColor(analyticsHelper.avatarColor((String) r[2]))
                .questionText((String) r[3])
                .subjectName((String) r[4])
                .chapterName((String) r[5])
                .askedAt((LocalDateTime) r[6])
                .timeAgo(analyticsHelper.timeAgo((LocalDateTime) r[6]))
                .urgent((boolean) r[7])
                .build()
        ).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------
    private List<TopicPerformanceResponse> mapTopics(List<Object[]> rows) {
        return rows.stream().map(r -> TopicPerformanceResponse.builder()
                .chapterId(toLong(r[0]))
                .chapterName((String) r[1])
                .subjectName((String) r[2])
                .studentCount(toInt(r[3]))
                .averageAccuracy(toDouble(r[4]))
                .build()
        ).collect(Collectors.toList());
    }

    private long toLong(Object o) { return o == null ? 0L : ((Number) o).longValue(); }
    private int  toInt(Object o)  { return o == null ? 0  : ((Number) o).intValue();  }
    private double toDouble(Object o) { return o == null ? 0.0 : ((Number) o).doubleValue(); }
}
