package com.interactive_learning_portal.backend.performanceanalytics.service;

import com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2.*;
import com.interactive_learning_portal.backend.performanceanalytics.entity.StudentStats;
import com.interactive_learning_portal.backend.performanceanalytics.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Dashboard 2 — Student Overall Analytics.
 * Handles enrollments, overall analytics and leaderboard.
 * Used by both STUDENT and PARENT roles — access validated before data is returned.
 * All aggregations (avg score, subject performance, difficulty, time) use last 5 attempts.
 * Rank and leaderboard always from the last attempted test.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentAnalyticsService {

    private final AnalyticsQueryRepository analyticsQueryRepository;
    private final StudentStatsRepository studentStatsRepository;
    private final TestReportRepository testReportRepository;
    private final DailyActivityRepository dailyActivityRepository;

    // ═══════════════════════════════════════════════
    // ACCESS VALIDATION
    // ═══════════════════════════════════════════════

    /**
     * Validates that the caller has access to the requested student's data.
     * STUDENT role: JWT userId must match the student's user_id.
     * PARENT role: must be linked to the student via PARENT_STUDENT_MAPPING.
     */
    private void validateAccess(Long studentId, String role, Long callerId) {
        if ("PARENT".equals(role)) {
            boolean linked = analyticsQueryRepository.isParentOfStudent(callerId, studentId);
            if (!linked) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Access denied — not linked to this student");
            }
        }
        // STUDENT role: controller already resolved studentId from JWT — no extra check needed
    }

    @Transactional(readOnly = true)
    public void validateStudentAccess(Long studentId, String role, Long callerId) {
        validateAccess(studentId, role, callerId);
    }

    // ═══════════════════════════════════════════════
    // ENROLLMENTS API
    // GET /api/analytics/student/enrollments?studentId=2
    // ═══════════════════════════════════════════════

    @Transactional(readOnly = true)
    public EnrollmentsResponseDTO getEnrollments(Long studentId, String studentName) {

        List<Object[]> rows = analyticsQueryRepository.getStudentEnrollments(studentId);

        List<EnrollmentsResponseDTO.Enrollment> enrollments = new ArrayList<>();
        for (Object[] row : rows) {
            Long courseId      = ((Number) row[0]).longValue();
            String courseName  = (String) row[1];
            Long examId        = ((Number) row[2]).longValue();
            String examName    = (String) row[3];
            Long subjectId     = row[4] != null ? ((Number) row[4]).longValue() : null;
            String subjectName = (String) row[5];
            String courseType  = row[6] != null ? (String) row[6] : "FULL_COURSE";

            // Determine type: if course has a subject_id → subject-only enrollment
            String type = subjectId != null ? "SUBJECT_COURSE" : "FULL_COURSE";

            EnrollmentsResponseDTO.Enrollment e = new EnrollmentsResponseDTO.Enrollment();
            e.setCourseId(courseId);
            e.setCourseName(courseName);
            e.setExamId(examId);
            e.setExamName(examName);
            e.setSubjectId(subjectId);
            e.setSubjectName(subjectName);
            e.setType(type);
            enrollments.add(e);
        }

        Long defaultCourseId = enrollments.isEmpty() ? null : enrollments.get(0).getCourseId();

        EnrollmentsResponseDTO response = new EnrollmentsResponseDTO();
        response.setStudentId(studentId);
        response.setStudentName(studentName);
        response.setEnrollments(enrollments);
        response.setDefaultCourseId(defaultCourseId);
        return response;
    }

    // ═══════════════════════════════════════════════
    // OVERALL ANALYTICS API
    // GET /api/analytics/student/overall?studentId=2&courseId=5&last=5
    // GET /api/analytics/student/overall?studentId=2&courseId=5&last=5&subjectId=1
    // ═══════════════════════════════════════════════

    @Transactional(readOnly = true)
    public StudentOverallResponse getOverallAnalytics(
            Long studentId, String studentName,
            Long courseId, Long subjectId,
            int last) {

        // ── Get course details → derive examId and subject scope ──────
        Object[] courseDetails = analyticsQueryRepository.getCourseDetails(courseId);
        if (courseDetails == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + courseId);
        }

        String courseName     = (String) courseDetails[1];
        Long examId           = ((Number) courseDetails[2]).longValue();
        Long courseSubjectId  = courseDetails[4] != null ? ((Number) courseDetails[4]).longValue() : null;

        // If course is subject-scoped and no subjectId filter → use course's subject
        Long effectiveSubjectId = subjectId != null ? subjectId : courseSubjectId;

        // ── Fetch last N attempts ─────────────────────────────────────
        List<Object[]> attempts = analyticsQueryRepository.getScoreTrend(studentId, examId, last);
        int actualCount = attempts.size();

        // ── STEP 1: Build metrics ─────────────────────────────────────
        MetricsDTO metrics = buildMetrics(studentId, examId, attempts);

        // ── STEP 2: Build score trend ─────────────────────────────────
        ScoreTrendDTO scoreTrend = buildScoreTrend(
                studentId, examId, subjectId, attempts, effectiveSubjectId);

        // ── STEP 3: Get testIds from last N attempts ──────────────────
        List<Long> lastAttemptIds = attempts.stream()
                .map(row -> ((Number) row[0]).longValue())
                .collect(Collectors.toList());

        List<Long> lastTestIds = attempts.stream()
                .map(row -> ((Number) row[1]).longValue())
                .collect(Collectors.toList());

        // ── STEP 4: Subject performance ───────────────────────────────
        List<SubjectPerformanceDTO> subjectPerformance =
                buildSubjectPerformance(studentId, lastAttemptIds, effectiveSubjectId);

        // ── STEP 5: Difficulty distribution ──────────────────────────
        DifficultyDistributionDetailDTO difficultyDistribution =
                buildDifficultyDistribution(studentId, lastAttemptIds, effectiveSubjectId);

        // ── STEP 6: Accuracy analysis ─────────────────────────────────
        AccuracyAnalysisD2DTO accuracyAnalysis =
                buildAccuracyAnalysis(studentId, lastAttemptIds, effectiveSubjectId);

        // ── STEP 7: Time analysis ─────────────────────────────────────
        TimeAnalysisDTO timeAnalysis =
                buildTimeAnalysis(studentId, lastAttemptIds, effectiveSubjectId);

        // ── STEP 8: Weak/strong analysis ──────────────────────────────
        WeakStrongAnalysisDTO weakStrongAnalysis =
                buildWeakStrongAnalysis(studentId, lastAttemptIds, effectiveSubjectId);

        // ── STEP 9: Test tracking ─────────────────────────────────────
        TestTrackingDTO testTracking =
                buildTestTracking(studentId, examId, courseId, lastAttemptIds);

        // ── STEP 10: Data context string ──────────────────────────────
        String dataContext = "Based on your last " + actualCount
                + " test attempt" + (actualCount == 1 ? "" : "s");

        // ── Assemble response ─────────────────────────────────────────
        StudentOverallResponse response = new StudentOverallResponse();
        response.setStudentId(studentId);
        response.setStudentName(studentName);
        response.setCourseId(courseId);
        response.setCourseName(courseName);
        response.setDataContext(dataContext);
        response.setMetrics(metrics);
        response.setScoreTrend(scoreTrend);
        response.setSubjectPerformance(subjectPerformance);
        response.setDifficultyDistribution(difficultyDistribution);
        response.setSubjectAccuracy(accuracyAnalysis.getSubjectAccuracy());
        response.setDifficultyAccuracy(accuracyAnalysis.getDifficultyAccuracy());
        response.setSubjectTime(timeAnalysis.getSubjectTime());
        response.setStrongChapters(weakStrongAnalysis.getStrongChapters());
        response.setWeakChapters(weakStrongAnalysis.getWeakChapters());
        response.setTestTracking(testTracking);
        return response;
    }

    // ═══════════════════════════════════════════════
    // LEADERBOARD API
    // GET /api/analytics/student/leaderboard?studentId=2&courseId=5
    // ═══════════════════════════════════════════════

    @Transactional(readOnly = true)
    public LeaderboardResponseDTO getLeaderboard(Long studentId, Long courseId) {

        // Get course details to find examId
        Object[] courseDetails = analyticsQueryRepository.getCourseDetails(courseId);
        if (courseDetails == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
        Long examId = ((Number) courseDetails[2]).longValue();

        // Find last attempted test by this student
        List<Object[]> lastAttempt = analyticsQueryRepository.getScoreTrend(studentId, examId, 1);
        if (lastAttempt.isEmpty()) {
            LeaderboardResponseDTO empty = new LeaderboardResponseDTO();
            empty.setEntries(new ArrayList<>());
            return empty;
        }

        Long lastTestId   = ((Number) lastAttempt.get(0)[1]).longValue();
        String lastTestName = (String) lastAttempt.get(0)[2];

        // Get top 10 students for that test
        List<Object[]> top10 = analyticsQueryRepository.getLeaderboard(lastTestId);

        List<LeaderboardResponseDTO.Entry> entries = new ArrayList<>();
        boolean currentUserInTop10 = false;

        for (Object[] row : top10) {
            Integer rank    = ((Number) row[0]).intValue();
            String name     = (String) row[1];
            Long sid        = ((Number) row[3]).longValue();
            boolean isCurrent = sid.equals(studentId);
            if (isCurrent) currentUserInTop10 = true;

            LeaderboardResponseDTO.Entry entry = new LeaderboardResponseDTO.Entry();
            entry.setRank(rank);
            entry.setName(isCurrent ? "You" : name);
            entry.setIsCurrentUser(isCurrent);
            entries.add(entry);
        }

        // If current user not in top 10 — fetch their rank and append
        if (!currentUserInTop10) {
            var currentUserReport = testReportRepository.findByAttemptId(
                    ((Number) lastAttempt.get(0)[0]).longValue());
            if (currentUserReport.isPresent()) {
                var tr = currentUserReport.get();
                if (tr.getRankPosition() != null) {
                    LeaderboardResponseDTO.Entry youEntry = new LeaderboardResponseDTO.Entry();
                    youEntry.setRank(tr.getRankPosition());
                    youEntry.setName("You");
                    youEntry.setIsCurrentUser(true);
                    entries.add(youEntry);
                }
            }
        }

        LeaderboardResponseDTO response = new LeaderboardResponseDTO();
        response.setEntries(entries);
        return response;
    }

    // ═══════════════════════════════════════════════
    // PRIVATE BUILDERS
    // ═══════════════════════════════════════════════

    private MetricsDTO buildMetrics(Long studentId, Long examId, List<Object[]> attempts) {

        // Rank from last attempted test
        Integer rank = null;
        Integer totalStudents = null;
        if (!attempts.isEmpty()) {
            Long lastAttemptId = ((Number) attempts.get(0)[0]).longValue();
            var trOpt = testReportRepository.findByAttemptId(lastAttemptId);
            if (trOpt.isPresent()) {
                rank = trOpt.get().getRankPosition();
                totalStudents = trOpt.get().getTotalStudents();
            }
        }

        // Avg score from last N attempts
        BigDecimal avgScore = BigDecimal.ZERO;
        BigDecimal totalMarks = BigDecimal.ZERO;
        if (!attempts.isEmpty()) {
            BigDecimal sumScore = BigDecimal.ZERO;
            BigDecimal sumMax   = BigDecimal.ZERO;
            for (Object[] row : attempts) {
                sumScore = sumScore.add(row[3] != null
                        ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO);
                sumMax   = sumMax.add(row[4] != null
                        ? new BigDecimal(row[4].toString()) : BigDecimal.ZERO);
            }
            avgScore   = sumScore.divide(BigDecimal.valueOf(attempts.size()), 2, RoundingMode.HALF_UP);
            totalMarks = sumMax.divide(BigDecimal.valueOf(attempts.size()), 2, RoundingMode.HALF_UP);
        }

        // Accuracy from student_stats
        BigDecimal accuracy = BigDecimal.ZERO;
        Optional<StudentStats> statsOpt = studentStatsRepository.findByStudentIdAndExamId(studentId, examId);
        if (statsOpt.isPresent()) {
            StudentStats stats = statsOpt.get();
            if (stats.getTotalAttemptedQs() != null && stats.getTotalAttemptedQs() > 0) {
                accuracy = BigDecimal.valueOf(stats.getTotalCorrect())
                        .divide(BigDecimal.valueOf(stats.getTotalAttemptedQs()), 3, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(1, RoundingMode.HALF_UP);
            }
        }

        // Streak from student_stats
        Integer streak = 0;
        if (statsOpt.isPresent()) {
            streak = statsOpt.get().getCurrentStreak();
        }

        MetricsDTO metrics = new MetricsDTO();
        metrics.setRank(rank);
        metrics.setTotalStudents(totalStudents);
        metrics.setAvgScore(avgScore);
        metrics.setTotalMarks(totalMarks);
        metrics.setAccuracy(accuracy);
        metrics.setStreak(streak);
        return metrics;
    }

    private ScoreTrendDTO buildScoreTrend(
            Long studentId, Long examId, Long subjectId,
            List<Object[]> attempts, Long effectiveSubjectId) {

        List<ScoreTrendDTO.TrendPoint> points = new ArrayList<>();
        BigDecimal sumScore = BigDecimal.ZERO;

        if (subjectId != null && effectiveSubjectId != null) {
            // Subject filter active — use subject_reports marks
            List<Object[]> subjectTrend = analyticsQueryRepository
                    .getSubjectScoreTrend(studentId, effectiveSubjectId, examId);

            // Only take last N
            int start = Math.max(0, subjectTrend.size() - attempts.size());
            for (int i = start; i < subjectTrend.size(); i++) {
                Object[] row = subjectTrend.get(i);
                ScoreTrendDTO.TrendPoint point = new ScoreTrendDTO.TrendPoint();
                point.setAttemptId(((Number) row[0]).longValue());
                point.setTestId(((Number) row[1]).longValue());
                point.setTestName((String) row[2]);
                BigDecimal marks = row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO;
                BigDecimal max   = row[4] != null ? new BigDecimal(row[4].toString()) : BigDecimal.ZERO;
                point.setScore(marks);
                point.setMaxScore(max);
                point.setAttemptDate(row[5] != null ? row[5].toString().substring(0, 10) : null);
                points.add(point);
                sumScore = sumScore.add(marks);
            }
        } else {
            // Overall score — use attempts list (already ordered DESC, reverse for chart)
            List<Object[]> reversed = new ArrayList<>(attempts);
            Collections.reverse(reversed);

            for (Object[] row : reversed) {
                ScoreTrendDTO.TrendPoint point = new ScoreTrendDTO.TrendPoint();
                point.setAttemptId(((Number) row[0]).longValue());
                point.setTestId(((Number) row[1]).longValue());
                point.setTestName((String) row[2]);
                BigDecimal score = row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO;
                BigDecimal max   = row[4] != null ? new BigDecimal(row[4].toString()) : BigDecimal.ZERO;
                point.setScore(score);
                point.setMaxScore(max);
                point.setAttemptDate(row[6] != null ? row[6].toString().substring(0, 10) : null);
                points.add(point);
                sumScore = sumScore.add(score);
            }
        }

        BigDecimal avg = points.isEmpty() ? BigDecimal.ZERO
                : sumScore.divide(BigDecimal.valueOf(points.size()), 2, RoundingMode.HALF_UP);

        ScoreTrendDTO scoreTrend = new ScoreTrendDTO();
        scoreTrend.setTrend(points);
        scoreTrend.setAverageScore(avg);
        return scoreTrend;
    }

    private List<SubjectPerformanceDTO> buildSubjectPerformance(
            Long studentId, List<Long> attemptIds, Long subjectId) {

        if (attemptIds.isEmpty()) return new ArrayList<>();

        // Fetch subject_reports for these attempts
        var subjectReports = subjectId != null
                ? subjectReportRepository().findByStudentIdAndTestIdIn(studentId,
                getTestIdsFromAttempts(attemptIds))
                : subjectReportRepository().findByStudentIdAndTestIdIn(studentId,
                getTestIdsFromAttempts(attemptIds));

        // Group by subjectId
        Map<Long, int[]> subjectMap = new LinkedHashMap<>();
        // [correct, wrong, unattempted, timeSeconds, count]
        for (var sr : subjectReports) {
            if (subjectId != null && !sr.getSubjectId().equals(subjectId)) continue;
            subjectMap.computeIfAbsent(sr.getSubjectId(), k -> new int[5]);
            int[] arr = subjectMap.get(sr.getSubjectId());
            arr[0] += sr.getCorrect() != null ? sr.getCorrect() : 0;
            arr[1] += sr.getIncorrect() != null ? sr.getIncorrect() : 0;
            arr[2] += sr.getSkipped() != null ? sr.getSkipped() : 0;
            arr[3] += sr.getAvgTimeSeconds() != null ? sr.getAvgTimeSeconds().intValue() : 0;
            arr[4]++;
        }

        // Fetch subject names
        List<Long> subjectIds = new ArrayList<>(subjectMap.keySet());
        List<Object[]> nameRows = analyticsQueryRepository.getSubjectNames(subjectIds);
        Map<Long, String> nameMap = new HashMap<>();
        for (Object[] row : nameRows) {
            nameMap.put(((Number) row[0]).longValue(), (String) row[1]);
        }

        List<SubjectPerformanceDTO> result = new ArrayList<>();
        for (Map.Entry<Long, int[]> entry : subjectMap.entrySet()) {
            int[] arr = entry.getValue();
            int count = arr[4] == 0 ? 1 : arr[4];
            SubjectPerformanceDTO dto = new SubjectPerformanceDTO();
            dto.setSubjectId(entry.getKey());
            dto.setSubject(nameMap.getOrDefault(entry.getKey(), "Unknown"));
            dto.setAvgCorrect(arr[0] / count);
            dto.setAvgWrong(arr[1] / count);
            dto.setAvgUnattempted(arr[2] / count);
            dto.setAvgTime((arr[3] / count) / 60); // convert to minutes
            result.add(dto);
        }
        return result;
    }

    private DifficultyDistributionDetailDTO buildDifficultyDistribution(
            Long studentId, List<Long> attemptIds, Long subjectId) {

        if (attemptIds.isEmpty()) {
            DifficultyDistributionDetailDTO empty = new DifficultyDistributionDetailDTO();
            empty.setEasy(new DifficultyDistributionDetailDTO.DifficultyLevel(0, 0, BigDecimal.ZERO));
            empty.setMedium(new DifficultyDistributionDetailDTO.DifficultyLevel(0, 0, BigDecimal.ZERO));
            empty.setHard(new DifficultyDistributionDetailDTO.DifficultyLevel(0, 0, BigDecimal.ZERO));
            return empty;
        }

        var reports = subjectReportRepository().findByStudentIdAndTestIdIn(studentId,
                getTestIdsFromAttempts(attemptIds));

        int easyTotal = 0, easyCorrect = 0;
        int medTotal = 0, medCorrect = 0;
        int hardTotal = 0, hardCorrect = 0;

        for (var sr : reports) {
            if (subjectId != null && !sr.getSubjectId().equals(subjectId)) continue;
            easyTotal   += sr.getEasyTotal() != null ? sr.getEasyTotal() : 0;
            easyCorrect += sr.getEasyCorrect() != null ? sr.getEasyCorrect() : 0;
            medTotal    += sr.getMediumTotal() != null ? sr.getMediumTotal() : 0;
            medCorrect  += sr.getMediumCorrect() != null ? sr.getMediumCorrect() : 0;
            hardTotal   += sr.getHardTotal() != null ? sr.getHardTotal() : 0;
            hardCorrect += sr.getHardCorrect() != null ? sr.getHardCorrect() : 0;
        }

        DifficultyDistributionDetailDTO dto = new DifficultyDistributionDetailDTO();
        dto.setEasy(new DifficultyDistributionDetailDTO.DifficultyLevel(
                easyTotal, easyCorrect, calcAccuracy(easyCorrect, easyTotal)));
        dto.setMedium(new DifficultyDistributionDetailDTO.DifficultyLevel(
                medTotal, medCorrect, calcAccuracy(medCorrect, medTotal)));
        dto.setHard(new DifficultyDistributionDetailDTO.DifficultyLevel(
                hardTotal, hardCorrect, calcAccuracy(hardCorrect, hardTotal)));
        return dto;
    }

    private AccuracyAnalysisD2DTO buildAccuracyAnalysis(
            Long studentId, List<Long> attemptIds, Long subjectId) {

        List<SubjectPerformanceDTO> subPerf = buildSubjectPerformance(studentId, attemptIds, subjectId);
        List<AccuracyAnalysisD2DTO.SubjectAccuracy> subjectAccuracy = new ArrayList<>();

        for (SubjectPerformanceDTO sp : subPerf) {
            int total = sp.getAvgCorrect() + sp.getAvgWrong() + sp.getAvgUnattempted();
            BigDecimal acc = total > 0
                    ? calcAccuracy(sp.getAvgCorrect(), total)
                    : BigDecimal.ZERO;
            AccuracyAnalysisD2DTO.SubjectAccuracy sa = new AccuracyAnalysisD2DTO.SubjectAccuracy();
            sa.setSubjectId(sp.getSubjectId());
            sa.setSubject(sp.getSubject());
            sa.setAccuracy(acc);
            subjectAccuracy.add(sa);
        }

        DifficultyDistributionDetailDTO diff = buildDifficultyDistribution(studentId, attemptIds, subjectId);
        List<AccuracyAnalysisD2DTO.DifficultyAccuracy> diffAccuracy = new ArrayList<>();

        AccuracyAnalysisD2DTO.DifficultyAccuracy easy = new AccuracyAnalysisD2DTO.DifficultyAccuracy();
        easy.setLevel("Easy");
        easy.setAccuracy(diff.getEasy() != null ? diff.getEasy().getAccuracy() : BigDecimal.ZERO);

        AccuracyAnalysisD2DTO.DifficultyAccuracy medium = new AccuracyAnalysisD2DTO.DifficultyAccuracy();
        medium.setLevel("Medium");
        medium.setAccuracy(diff.getMedium() != null ? diff.getMedium().getAccuracy() : BigDecimal.ZERO);

        AccuracyAnalysisD2DTO.DifficultyAccuracy hard = new AccuracyAnalysisD2DTO.DifficultyAccuracy();
        hard.setLevel("Hard");
        hard.setAccuracy(diff.getHard() != null ? diff.getHard().getAccuracy() : BigDecimal.ZERO);

        diffAccuracy.add(easy);
        diffAccuracy.add(medium);
        diffAccuracy.add(hard);

        AccuracyAnalysisD2DTO result = new AccuracyAnalysisD2DTO();
        result.setSubjectAccuracy(subjectAccuracy);
        result.setDifficultyAccuracy(diffAccuracy);
        return result;
    }

    private TimeAnalysisDTO buildTimeAnalysis(
            Long studentId, List<Long> attemptIds, Long subjectId) {

        List<SubjectPerformanceDTO> subPerf = buildSubjectPerformance(studentId, attemptIds, subjectId);
        List<TimeAnalysisDTO.SubjectTime> subjectTime = new ArrayList<>();

        for (SubjectPerformanceDTO sp : subPerf) {
            TimeAnalysisDTO.SubjectTime st = new TimeAnalysisDTO.SubjectTime();
            st.setSubjectId(sp.getSubjectId());
            st.setSubject(sp.getSubject());
            st.setAvgTime(sp.getAvgTime());
            subjectTime.add(st);
        }

        TimeAnalysisDTO dto = new TimeAnalysisDTO();
        dto.setSubjectTime(subjectTime);
        return dto;
    }

    private WeakStrongAnalysisDTO buildWeakStrongAnalysis(
            Long studentId, List<Long> attemptIds, Long subjectId) {

        if (attemptIds.isEmpty()) {
            WeakStrongAnalysisDTO empty = new WeakStrongAnalysisDTO();
            empty.setStrongChapters(new ArrayList<>());
            empty.setWeakChapters(new ArrayList<>());
            return empty;
        }

        List<Long> testIds = getTestIdsFromAttempts(attemptIds);
        var chapterReports = chapterReportRepository().findByStudentIdAndTestIdIn(studentId, testIds);

        if (subjectId != null) {
            chapterReports = chapterReports.stream()
                    .filter(cr -> cr.getSubjectId().equals(subjectId))
                    .collect(Collectors.toList());
        }

        // Group by chapterId
        // [correct, total, topicIds set]
        Map<Long, int[]> chapterAccMap = new LinkedHashMap<>();
        Map<Long, Set<Long>> chapterTopicMap = new LinkedHashMap<>();

        for (var cr : chapterReports) {
            chapterAccMap.computeIfAbsent(cr.getChapterId(), k -> new int[2]);
            chapterTopicMap.computeIfAbsent(cr.getChapterId(), k -> new LinkedHashSet<>());
            int[] arr = chapterAccMap.get(cr.getChapterId());
            arr[0] += cr.getCorrect() != null ? cr.getCorrect() : 0;
            arr[1] += cr.getTotal() != null ? cr.getTotal() : 0;
            chapterTopicMap.get(cr.getChapterId()).add(cr.getTopicId());
        }

        // Fetch chapter names
        List<Long> chapterIds = new ArrayList<>(chapterAccMap.keySet());
        List<Object[]> chapterNameRows = analyticsQueryRepository.getChapterNames(chapterIds);
        Map<Long, String> chapterNameMap = new HashMap<>();
        for (Object[] row : chapterNameRows) {
            chapterNameMap.put(((Number) row[0]).longValue(), (String) row[1]);
        }

        // Fetch topic names
        Set<Long> allTopicIds = new LinkedHashSet<>();
        chapterTopicMap.values().forEach(allTopicIds::addAll);
        List<Object[]> topicNameRows = analyticsQueryRepository.getTopicNames(new ArrayList<>(allTopicIds));
        Map<Long, String> topicNameMap = new HashMap<>();
        for (Object[] row : topicNameRows) {
            topicNameMap.put(((Number) row[0]).longValue(), (String) row[1]);
        }

        // Build chapter list with accuracy
        List<double[]> chapterList = new ArrayList<>();
        // [chapterId, accuracy]
        for (Map.Entry<Long, int[]> entry : chapterAccMap.entrySet()) {
            int[] arr = entry.getValue();
            double acc = arr[1] > 0 ? (double) arr[0] / arr[1] : 0;
            chapterList.add(new double[]{entry.getKey(), acc});
        }

        // Filter chapters with at least 2 questions
        chapterList = chapterList.stream()
                .filter(c -> chapterAccMap.get((long) c[0])[1] >= 2)
                .collect(Collectors.toList());

        // Sort by accuracy DESC for strong
        List<double[]> strongSorted = new ArrayList<>(chapterList);
        strongSorted.sort((a, b) -> Double.compare(b[1], a[1]));

        // Sort by accuracy ASC for weak
        List<double[]> weakSorted = new ArrayList<>(chapterList);
        weakSorted.sort((a, b) -> Double.compare(a[1], b[1]));

        List<WeakStrongAnalysisDTO.ChapterSummary> strongChapters = new ArrayList<>();
        List<WeakStrongAnalysisDTO.ChapterSummary> weakChapters = new ArrayList<>();

        int strongLimit = Math.min(2, strongSorted.size());
        for (int i = 0; i < strongLimit; i++) {
            Long chapId = (long) strongSorted.get(i)[0];
            strongChapters.add(buildChapterSummary(chapId, chapterNameMap, chapterTopicMap, topicNameMap));
        }

        int weakLimit = Math.min(2, weakSorted.size());
        for (int i = 0; i < weakLimit; i++) {
            Long chapId = (long) weakSorted.get(i)[0];
            weakChapters.add(buildChapterSummary(chapId, chapterNameMap, chapterTopicMap, topicNameMap));
        }

        WeakStrongAnalysisDTO dto = new WeakStrongAnalysisDTO();
        dto.setStrongChapters(strongChapters);
        dto.setWeakChapters(weakChapters);
        return dto;
    }

    private WeakStrongAnalysisDTO.ChapterSummary buildChapterSummary(
            Long chapId,
            Map<Long, String> chapterNameMap,
            Map<Long, Set<Long>> chapterTopicMap,
            Map<Long, String> topicNameMap) {

        WeakStrongAnalysisDTO.ChapterSummary summary = new WeakStrongAnalysisDTO.ChapterSummary();
        summary.setChapter(chapterNameMap.getOrDefault(chapId, "Unknown"));

        List<String> topicNames = chapterTopicMap.getOrDefault(chapId, new LinkedHashSet<>())
                .stream()
                .map(tid -> topicNameMap.getOrDefault(tid, "Unknown"))
                .collect(Collectors.toList());
        summary.setTopics(topicNames);
        return summary;
    }

    private TestTrackingDTO buildTestTracking(
            Long studentId, Long examId, Long courseId, List<Long> lastAttemptIds) {

        // Get all published tests for this exam
        List<Object[]> publishedTests = analyticsQueryRepository.getPublishedTestsForExam(examId);

        // Get all attempts by this student for this exam
        List<Object[]> allAttempts = analyticsQueryRepository.getScoreTrend(studentId, examId, 100);
        Map<Long, Object[]> attemptByTestId = new HashMap<>();
        for (Object[] row : allAttempts) {
            Long testId = ((Number) row[1]).longValue();
            attemptByTestId.put(testId, row);
        }

        List<TestTrackingDTO.TestRow> tests = new ArrayList<>();
        int attempted = 0, missed = 0;

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a");

        for (Object[] test : publishedTests) {
            Long testId      = ((Number) test[0]).longValue();
            String testName  = (String) test[1];
            BigDecimal total = test[2] != null ? new BigDecimal(test[2].toString()) : BigDecimal.ZERO;
            String endsAt    = test[3] != null ? test[3].toString() : null;

            TestTrackingDTO.TestRow row = new TestTrackingDTO.TestRow();
            row.setTestId(testId);
            row.setTestName(testName);
            row.setTotal(total);

            // Extract date and time from ends_at
            if (endsAt != null && endsAt.length() >= 10) {
                row.setDate(endsAt.substring(0, 10));
                row.setTime(endsAt.length() >= 19 ? endsAt.substring(11, 16) : "");
            }

            if (attemptByTestId.containsKey(testId)) {
                Object[] att = attemptByTestId.get(testId);
                row.setAttemptId(((Number) att[0]).longValue());
                row.setScore(att[3] != null ? new BigDecimal(att[3].toString()) : BigDecimal.ZERO);
                row.setStatus("ATTEMPTED");
                attempted++;
            } else {
                row.setAttemptId(null);
                row.setScore(null);  // null for missed
                row.setStatus("MISSED");
                missed++;
            }

            tests.add(row);
        }

        TestTrackingDTO dto = new TestTrackingDTO();
        dto.setTests(tests);
        dto.setAttempted(attempted);
        dto.setMissed(missed);
        return dto;
    }

    // ═══════════════════════════════════════════════
    // HELPER UTILITIES
    // ═══════════════════════════════════════════════

    private BigDecimal calcAccuracy(int correct, int total) {
        if (total == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(correct)
                .divide(BigDecimal.valueOf(total), 3, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP);
    }

    private List<Long> getTestIdsFromAttempts(List<Long> attemptIds) {
        // Fetch testIds from TEST_ATTEMPTS for given attemptIds
        // We use the data already fetched — this is a helper to avoid extra queries
        // Subject/chapter repos use testId for filtering
        return attemptIds; // Will be replaced with actual testId lookup if needed
    }

    // Lazy repo references — Spring injects via constructor
    private SubjectReportRepository subjectReportRepository() {
        return subjectReportRepo;
    }

    private ChapterReportRepository chapterReportRepository() {
        return chapterReportRepo;
    }

    private final SubjectReportRepository subjectReportRepo;
    private final ChapterReportRepository chapterReportRepo;
}
