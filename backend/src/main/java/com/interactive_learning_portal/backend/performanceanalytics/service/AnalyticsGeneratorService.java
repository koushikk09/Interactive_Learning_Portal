package com.interactive_learning_portal.backend.performanceanalytics.service;

import com.interactive_learning_portal.backend.performanceanalytics.entity.*;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamSubjectRepository;
import com.interactive_learning_portal.backend.performanceanalytics.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsGeneratorService {

    private final AnalyticsQueryRepository analyticsQueryRepository;
    private final TestReportRepository testReportRepository;
    private final SubjectReportRepository subjectReportRepository;
    private final ChapterReportRepository chapterReportRepository;
    private final StudentStatsRepository studentStatsRepository;
    private final DailyActivityRepository dailyActivityRepository;
    private final ExamSubjectRepository examSubjectRepository;

    @Transactional
    public void generateForAttempt(Long attemptId) {
        Object[] meta = analyticsQueryRepository.getTestMetadata(attemptId);
        if (meta == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found: " + attemptId);
        }

        Long testId = ((Number) meta[1]).longValue();
        Long examId = ((Number) meta[3]).longValue();
        Long studentId = ((Number) meta[19]).longValue();
        BigDecimal score = decimal(meta[11]);
        BigDecimal percentage = decimal(meta[13]);
        LocalDateTime submittedAt = meta[8] != null ? LocalDateTime.parse(meta[8].toString().replace(" ", "T")) : LocalDateTime.now();
        String attemptStatus = stringVal(meta[20]);

        if (!"SUBMITTED".equalsIgnoreCase(attemptStatus) && !"EVALUATED".equalsIgnoreCase(attemptStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Analytics can be generated only for submitted attempts: " + attemptId
            );
        }

        List<Object[]> answers = analyticsQueryRepository.getAnswersWithQuestions(attemptId, null);
        BigDecimal maxScore = answers.stream()
                .map(row -> row[9] != null ? new BigDecimal(row[9].toString()) : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int correct = 0;
        int incorrect = 0;
        int skipped = 0;
        for (Object[] row : answers) {
            Boolean isCorrect = boolVal(row[7]);
            if (isCorrect == null && row[11] == null) {
                skipped++;
            } else if (Boolean.TRUE.equals(isCorrect)) {
                correct++;
            } else {
                incorrect++;
            }
        }
        int timeTakenSeconds = deriveTimeTakenSeconds(meta);

        TestReport testReport = buildTestReport(
                attemptId, studentId, testId, score, maxScore, percentage,
                correct, incorrect, skipped, timeTakenSeconds, answers);
        testReportRepository.findByAttemptId(attemptId)
                .ifPresent(existing -> testReport.setId(existing.getId()));
        testReportRepository.save(testReport);

        subjectReportRepository.deleteByAttemptId(attemptId);
        chapterReportRepository.deleteByAttemptId(attemptId);
        subjectReportRepository.flush();
        chapterReportRepository.flush();

        subjectReportRepository.saveAll(buildSubjectReports(attemptId, studentId, testId, examId, answers));
        chapterReportRepository.saveAll(buildChapterReports(attemptId, studentId, testId, answers));

        upsertDailyActivity(studentId, submittedAt.toLocalDate());
        upsertStudentStats(studentId, examId);
    }

    @Transactional
    public int generateForTest(Long testId) {
        List<Long> attemptIds = analyticsQueryRepository.getSubmittedAttemptIdsByTestId(testId);
        if (attemptIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No submitted attempts found for test: " + testId
            );
        }

        for (Long attemptId : attemptIds) {
            generateForAttempt(attemptId);
        }

        recomputeRankingsForTest(testId);
        return attemptIds.size();
    }

    private TestReport buildTestReport(
            Long attemptId,
            Long studentId,
            Long testId,
            BigDecimal score,
            BigDecimal maxScore,
            BigDecimal percentage,
            int correct,
            int incorrect,
            int skipped,
            int timeTakenSeconds,
            List<Object[]> answers) {

        BigDecimal marksGained = BigDecimal.ZERO;
        BigDecimal marksLost = BigDecimal.ZERO;

        for (Object[] row : answers) {
            BigDecimal marks = decimal(row[8]);
            if (marks.signum() >= 0) {
                marksGained = marksGained.add(marks);
            } else {
                marksLost = marksLost.add(marks.abs());
            }
        }

        TestReport report = new TestReport();
        report.setAttemptId(attemptId);
        report.setStudentId(studentId);
        report.setTestId(testId);
        report.setTotalScore(score);
        report.setMaxScore(maxScore);
        report.setPercentage(percentage);
        report.setCorrectCount(correct);
        report.setIncorrectCount(incorrect);
        report.setSkippedCount(skipped);
        report.setMarksGained(marksGained);
        report.setMarksLost(marksLost);
        report.setTimeTakenSeconds(timeTakenSeconds);
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        return report;
    }

    private List<SubjectReport> buildSubjectReports(Long attemptId, Long studentId, Long testId, Long examId, List<Object[]> answers) {
        Map<Long, SubjectAccumulator> bySubject = new LinkedHashMap<>();

        for (Object[] row : answers) {
            Long subjectId = longVal(row[2]);
            SubjectAccumulator acc = bySubject.computeIfAbsent(subjectId, k -> new SubjectAccumulator());
            acc.consume(row);
        }

        List<SubjectReport> reports = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Map.Entry<Long, SubjectAccumulator> entry : bySubject.entrySet()) {
            ExamSubjects examSubjectMapping = examSubjectRepository
                    .findByExamIdAndSubjectId(examId, entry.getKey())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Missing exam-subject mapping for exam " + examId + " and subject " + entry.getKey()
                    ));

            SubjectAccumulator acc = entry.getValue();
            SubjectReport report = new SubjectReport();
            report.setAttemptId(attemptId);
            report.setStudentId(studentId);
            report.setTestId(testId);
            report.setExamSubjectMapping(examSubjectMapping);
            report.setQuestionType("NONE");
            report.setTotalQuestions(acc.total);
            report.setCorrect(acc.correct);
            report.setIncorrect(acc.incorrect);
            report.setSkipped(acc.skipped);
            report.setMarksObtained(acc.marksObtained);
            report.setMaxMarks(acc.maxMarks);
            report.setMarksLost(acc.marksLost);
            report.setEasyCorrect(acc.easyCorrect);
            report.setEasyTotal(acc.easyTotal);
            report.setMediumCorrect(acc.mediumCorrect);
            report.setMediumTotal(acc.mediumTotal);
            report.setHardCorrect(acc.hardCorrect);
            report.setHardTotal(acc.hardTotal);
            report.setAvgTimeSeconds(avgSeconds(acc.totalTimeSeconds, acc.total));
            report.setCreatedAt(now);
            reports.add(report);
        }
        return reports;
    }

    private List<ChapterReport> buildChapterReports(Long attemptId, Long studentId, Long testId, List<Object[]> answers) {
        Map<String, ChapterAccumulator> byChapterTopic = new LinkedHashMap<>();

        for (Object[] row : answers) {
            Long subjectId = longVal(row[2]);
            Long chapterId = longVal(row[3]);
            Long topicId = longVal(row[4]);
            String key = subjectId + ":" + chapterId + ":" + topicId;
            ChapterAccumulator acc = byChapterTopic.computeIfAbsent(key, k -> new ChapterAccumulator(subjectId, chapterId, topicId));
            acc.consume(row);
        }

        List<ChapterReport> reports = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (ChapterAccumulator acc : byChapterTopic.values()) {
            ChapterReport report = new ChapterReport();
            report.setAttemptId(attemptId);
            report.setStudentId(studentId);
            report.setTestId(testId);
            report.setSubjectId(acc.subjectId);
            report.setChapterId(acc.chapterId);
            report.setTopicId(acc.topicId);
            report.setTotal(acc.total);
            report.setCorrect(acc.correct);
            report.setIncorrect(acc.incorrect);
            report.setSkipped(acc.skipped);
            report.setMarksObtained(acc.marksObtained);
            report.setAvgTimeSeconds(avgSeconds(acc.totalTimeSeconds, acc.total));
            report.setEasyCorrect(acc.easyCorrect);
            report.setEasyTotal(acc.easyTotal);
            report.setMediumCorrect(acc.mediumCorrect);
            report.setMediumTotal(acc.mediumTotal);
            report.setHardCorrect(acc.hardCorrect);
            report.setHardTotal(acc.hardTotal);
            report.setCreatedAt(now);
            reports.add(report);
        }
        return reports;
    }

    private void recomputeRankingsForTest(Long testId) {
        List<TestReport> reports = testReportRepository.findByTestId(testId);
        reports.sort(Comparator.comparing(
                TestReport::getTotalScore,
                Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(TestReport::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())));

        int totalStudents = reports.size();
        BigDecimal totalStudentsBd = totalStudents == 0 ? BigDecimal.ONE : BigDecimal.valueOf(totalStudents);
        BigDecimal previousScore = null;
        int rank = 0;

        for (int i = 0; i < reports.size(); i++) {
            TestReport report = reports.get(i);
            BigDecimal currentScore = report.getTotalScore() == null ? BigDecimal.ZERO : report.getTotalScore();
            if (previousScore == null || currentScore.compareTo(previousScore) != 0) {
                rank = i + 1;
                previousScore = currentScore;
            }

            report.setRankPosition(rank);
            report.setTotalStudents(totalStudents);
            BigDecimal percentile = BigDecimal.valueOf(totalStudents - rank)
                    .divide(totalStudentsBd, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
            report.setPercentile(percentile);
            report.setUpdatedAt(LocalDateTime.now());
        }

        testReportRepository.saveAll(reports);
    }

    private void upsertStudentStats(Long studentId, Long examId) {
        StudentStats stats = studentStatsRepository.findByStudentIdAndExamId(studentId, examId)
                .orElseGet(StudentStats::new);

        Object[] aggregate = analyticsQueryRepository.getStudentExamAggregate(studentId, examId);
        long testsAttempted = analyticsQueryRepository.countSubmittedAttemptsByStudentAndExam(studentId, examId);
        long testsAvailable = analyticsQueryRepository.countPublishedTestsByExam(examId);

        stats.setStudentId(studentId);
        stats.setExamId(examId);
        stats.setTestsAttempted((int) testsAttempted);
        stats.setTestsAvailable((int) testsAvailable);
        stats.setAvgScorePercentage(aggregate != null ? decimal(aggregate[0]) : BigDecimal.ZERO);
        stats.setBestScorePercentage(aggregate != null ? decimal(aggregate[1]) : BigDecimal.ZERO);
        stats.setTotalCorrect(aggregate != null ? integer(aggregate[2]) : 0);
        stats.setTotalAttemptedQs(aggregate != null ? integer(aggregate[3]) : 0);

        stats.setBestRank(analyticsQueryRepository.getBestRankForStudentExam(studentId, examId));

        List<DailyActivity> activities = dailyActivityRepository.findByStudentIdOrderByActivityDateDesc(studentId);
        stats.setCurrentStreak(calculateCurrentStreak(activities));
        stats.setMaxStreak(calculateMaxStreak(activities));
        stats.setLastAttemptDate(activities.isEmpty() ? null : activities.get(0).getActivityDate());
        stats.setLastUpdatedAt(LocalDateTime.now());
        if (stats.getCreatedAt() == null) {
            stats.setCreatedAt(LocalDateTime.now());
        }

        studentStatsRepository.save(stats);
    }

    private void upsertDailyActivity(Long studentId, LocalDate activityDate) {
        dailyActivityRepository.findByStudentIdAndActivityDate(studentId, activityDate)
                .orElseGet(() -> {
                    DailyActivity activity = new DailyActivity();
                    activity.setStudentId(studentId);
                    activity.setActivityDate(activityDate);
                    activity.setCreatedAt(LocalDateTime.now());
                    return dailyActivityRepository.save(activity);
                });
    }

    private int calculateCurrentStreak(List<DailyActivity> activities) {
        if (activities.isEmpty()) {
            return 0;
        }

        int streak = 1;
        LocalDate previous = activities.get(0).getActivityDate();
        for (int i = 1; i < activities.size(); i++) {
            LocalDate current = activities.get(i).getActivityDate();
            if (current.plusDays(1).equals(previous)) {
                streak++;
                previous = current;
            } else if (current.equals(previous)) {
                previous = current;
            } else {
                break;
            }
        }
        return streak;
    }

    private int calculateMaxStreak(List<DailyActivity> activities) {
        if (activities.isEmpty()) {
            return 0;
        }

        List<LocalDate> dates = activities.stream()
                .map(DailyActivity::getActivityDate)
                .distinct()
                .sorted()
                .toList();

        int max = 1;
        int current = 1;
        for (int i = 1; i < dates.size(); i++) {
            if (dates.get(i - 1).plusDays(1).equals(dates.get(i))) {
                current++;
                max = Math.max(max, current);
            } else {
                current = 1;
            }
        }
        return max;
    }

    private BigDecimal avgSeconds(int totalSeconds, int count) {
        if (count <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(totalSeconds)
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal decimal(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }

    private int integer(Object value) {
        return value == null ? 0 : ((Number) value).intValue();
    }

    private Long longVal(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private String stringVal(Object value) {
        return value == null ? "" : value.toString();
    }

    private static final class SubjectAccumulator {
        int total;
        int correct;
        int incorrect;
        int skipped;
        int totalTimeSeconds;
        int easyCorrect;
        int easyTotal;
        int mediumCorrect;
        int mediumTotal;
        int hardCorrect;
        int hardTotal;
        BigDecimal marksObtained = BigDecimal.ZERO;
        BigDecimal maxMarks = BigDecimal.ZERO;
        BigDecimal marksLost = BigDecimal.ZERO;

        void consume(Object[] row) {
            total++;
            Boolean isCorrect = boolVal(row[7]);
            BigDecimal marks = row[8] == null ? BigDecimal.ZERO : new BigDecimal(row[8].toString());
            BigDecimal max = row[9] == null ? BigDecimal.ZERO : new BigDecimal(row[9].toString());
            totalTimeSeconds += row[10] == null ? 0 : ((Number) row[10]).intValue();
            marksObtained = marksObtained.add(marks);
            maxMarks = maxMarks.add(max);

            if (isCorrect == null && row[11] == null) {
                skipped++;
            } else if (isCorrect) {
                correct++;
            } else {
                incorrect++;
                if (marks.signum() < 0) {
                    marksLost = marksLost.add(marks.abs());
                }
            }

            String difficulty = row[5] == null ? "" : row[5].toString().toUpperCase(Locale.ROOT);
            switch (difficulty) {
                case "EASY":
                    easyTotal++;
                    if (Boolean.TRUE.equals(isCorrect)) {
                        easyCorrect++;
                    }
                    break;
                case "MEDIUM":
                    mediumTotal++;
                    if (Boolean.TRUE.equals(isCorrect)) {
                        mediumCorrect++;
                    }
                    break;
                case "HARD":
                    hardTotal++;
                    if (Boolean.TRUE.equals(isCorrect)) {
                        hardCorrect++;
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private static final class ChapterAccumulator {
        final Long subjectId;
        final Long chapterId;
        final Long topicId;
        int total;
        int correct;
        int incorrect;
        int skipped;
        int totalTimeSeconds;
        int easyCorrect;
        int easyTotal;
        int mediumCorrect;
        int mediumTotal;
        int hardCorrect;
        int hardTotal;
        BigDecimal marksObtained = BigDecimal.ZERO;

        ChapterAccumulator(Long subjectId, Long chapterId, Long topicId) {
            this.subjectId = subjectId;
            this.chapterId = chapterId;
            this.topicId = topicId;
        }

        void consume(Object[] row) {
            total++;
            Boolean isCorrect = boolVal(row[7]);
            BigDecimal marks = row[8] == null ? BigDecimal.ZERO : new BigDecimal(row[8].toString());
            totalTimeSeconds += row[10] == null ? 0 : ((Number) row[10]).intValue();
            marksObtained = marksObtained.add(marks);

            if (isCorrect == null && row[11] == null) {
                skipped++;
            } else if (isCorrect) {
                correct++;
            } else {
                incorrect++;
            }

            String difficulty = row[5] == null ? "" : row[5].toString().toUpperCase(Locale.ROOT);
            switch (difficulty) {
                case "EASY":
                    easyTotal++;
                    if (Boolean.TRUE.equals(isCorrect)) {
                        easyCorrect++;
                    }
                    break;
                case "MEDIUM":
                    mediumTotal++;
                    if (Boolean.TRUE.equals(isCorrect)) {
                        mediumCorrect++;
                    }
                    break;
                case "HARD":
                    hardTotal++;
                    if (Boolean.TRUE.equals(isCorrect)) {
                        hardCorrect++;
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private int deriveTimeTakenSeconds(Object[] meta) {
        if (meta[9] != null) {
            return ((Number) meta[9]).intValue();
        }
        if (meta[7] != null && meta[8] != null) {
            LocalDateTime start = LocalDateTime.parse(meta[7].toString().replace(" ", "T"));
            LocalDateTime end = LocalDateTime.parse(meta[8].toString().replace(" ", "T"));
            return (int) Duration.between(start, end).getSeconds();
        }
        return 0;
    }

    private static Boolean boolVal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof Number number) {
            return number.intValue() != 0;
        }
        return Boolean.parseBoolean(value.toString());
    }
}
