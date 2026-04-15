package com.interactive_learning_portal.backend.performanceanalytics.service;

import com.interactive_learning_portal.backend.performanceanalytics.dto.response.*;

import java.util.List;

public interface TeacherAnalyticsService {

    TeacherOverviewResponse getOverview(Long teacherId);

    List<AttendancePerClassResponse> getAttendancePerClass(Long teacherId, int last);

    List<UpcomingClassResponse> getUpcomingClasses(Long teacherId);

    List<AtRiskStudentResponse> getAtRiskStudents(Long teacherId, int threshold);

    List<TopPerformerResponse> getTopPerformers(Long teacherId, int limit);

    List<TopicPerformanceResponse> getWeakTopics(Long teacherId, int limit);

    List<TopicPerformanceResponse> getStrongTopics(Long teacherId, int limit);

    List<SubjectPerformanceTrendResponse> getSubjectPerformanceTrend(Long teacherId, Long subjectId);

    List<PendingDoubtResponse> getPendingDoubts(Long teacherId, int limit);
}
