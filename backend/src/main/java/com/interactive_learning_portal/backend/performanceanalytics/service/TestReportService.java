package com.interactive_learning_portal.backend.performanceanalytics.service;

import com.interactive_learning_portal.backend.performanceanalytics.dto.response.*;
import com.interactive_learning_portal.backend.performanceanalytics.entity.TestReport;
import com.interactive_learning_portal.backend.performanceanalytics.repository.AnalyticsQueryRepository;
import com.interactive_learning_portal.backend.performanceanalytics.repository.TestReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class TestReportService {

    @Autowired
    private TestReportRepository testReportRepository;

    @Autowired
    private AnalyticsQueryRepository analyticsQueryRepository;

    public TestReportResponse getTestReport(Long attemptId, Long subjectId) {

        // ── STEP 1: Fetch test metadata ──────────────────────────────
        Object[] meta = analyticsQueryRepository.getTestMetadata(attemptId);
        if (meta == null) {
            throw new RuntimeException("Attempt not found: " + attemptId);
        }

        TestInfoDTO testInfo = new TestInfoDTO();
        testInfo.setAttemptId(((Number) meta[0]).longValue());
        testInfo.setTestId(((Number) meta[1]).longValue());
        testInfo.setTestName((String) meta[2]);
        testInfo.setExamId(((Number) meta[3]).longValue());
        testInfo.setExamName((String) meta[4]);
        testInfo.setCourseId(((Number) meta[5]).longValue());
        testInfo.setCourseName((String) meta[6]);
        testInfo.setSubmittedAt(meta[8] != null ? meta[8].toString() : null);
        testInfo.setDurationMinutes(meta[10] != null ? ((Number) meta[10]).intValue() : null);

        // ── STEP 2: Build summary ────────────────────────────────────
        Optional<TestReport> testReportOpt = testReportRepository.findByAttemptId(attemptId);

        SummaryDTO summary = new SummaryDTO();
        summary.setScore(meta[11] != null ? new BigDecimal(meta[11].toString()) : BigDecimal.ZERO);

        // renamed: maxScore → total
        summary.setTotal(meta[12] != null ? new BigDecimal(meta[12].toString()) : BigDecimal.ZERO);

        summary.setPercentage(meta[13] != null ? new BigDecimal(meta[13].toString()) : BigDecimal.ZERO);
        summary.setAttempted(meta[14] != null ? ((Number) meta[14]).intValue() : 0);
        summary.setCorrect(meta[15] != null ? ((Number) meta[15]).intValue() : 0);
        summary.setIncorrect(meta[16] != null ? ((Number) meta[16]).intValue() : 0);
        summary.setUnattempted(meta[17] != null ? ((Number) meta[17]).intValue() : 0);
        summary.setTotalQuestions(meta[18] != null ? ((Number) meta[18]).intValue() : 0);

        // timeTaken in minutes (converted from seconds)
        int timeTakenSecs = meta[9] != null ? ((Number) meta[9]).intValue() : 0;
        summary.setTimeTaken(timeTakenSecs / 60);

        // maxTime = test duration in minutes
        summary.setMaxTime(meta[10] != null ? ((Number) meta[10]).intValue() : null);

        // Rank fields — null until rank job runs after test window closes
        if (testReportOpt.isPresent()) {
            TestReport tr = testReportOpt.get();
            summary.setRank(tr.getRankPosition());
            summary.setPercentile(tr.getPercentile());
            // renamed: totalStudentsAppeared → totalStudents
            summary.setTotalStudents(tr.getTotalStudents());
        }

        // Accuracy = correct / attempted (avoid divide by zero)
        int attempted = summary.getAttempted() != null ? summary.getAttempted() : 0;
        int correct = summary.getCorrect() != null ? summary.getCorrect() : 0;
        if (attempted > 0) {
            BigDecimal accuracy = BigDecimal.valueOf(correct)
                    .divide(BigDecimal.valueOf(attempted), 3, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(1, RoundingMode.HALF_UP);
            summary.setAccuracy(accuracy);
        } else {
            summary.setAccuracy(BigDecimal.ZERO);
        }

        // ── STEP 3: Fetch all answers with question metadata ─────────
        List<Object[]> answers = analyticsQueryRepository.getAnswersWithQuestions(attemptId, subjectId);

        // Fetch ALL subjects for this attempt regardless of subjectId filter
        // Used for availableSubjects dropdown — always show all
        List<Object[]> allAnswers = subjectId != null
                ? analyticsQueryRepository.getAnswersWithQuestions(attemptId, null)
                : answers;

        Set<Long> allSubjectIds = new LinkedHashSet<>();
        for (Object[] row : allAnswers) {
            allSubjectIds.add(((Number) row[2]).longValue());
        }

        List<Object[]> allSubjectNames = analyticsQueryRepository.getSubjectNames(new ArrayList<>(allSubjectIds));
        List<String> availableSubjects = new ArrayList<>();
        availableSubjects.add("ALL");
        for (Object[] sn : allSubjectNames) {
            availableSubjects.add((String) sn[1]);
        }

        // ── STEP 4: Build subject breakdown ──────────────────────────
        Map<Long, SubjectBreakdownDTO> subjectMap = new LinkedHashMap<>();

        for (Object[] row : answers) {
            Long subjId    = ((Number) row[2]).longValue();
            Long chapId    = ((Number) row[3]).longValue();
            Boolean isCorr = row[7] != null && (Boolean) row[7];
            BigDecimal marks = row[8] != null ? new BigDecimal(row[8].toString()) : BigDecimal.ZERO;
            BigDecimal maxM  = row[9] != null ? new BigDecimal(row[9].toString()) : BigDecimal.ZERO;
            int timeSpent  = row[10] != null ? ((Number) row[10]).intValue() : 0;

            SubjectBreakdownDTO subj = subjectMap.getOrDefault(subjId, new SubjectBreakdownDTO());
            subj.setSubjectId(subjId);
            subj.setQuestions((subj.getQuestions() == null ? 0 : subj.getQuestions()) + 1);
            subj.setTimeTakenSeconds((subj.getTimeTakenSeconds() == null ? 0 : subj.getTimeTakenSeconds()) + timeSpent);

            if (isCorr) {
                subj.setCorrect((subj.getCorrect() == null ? 0 : subj.getCorrect()) + 1);
                subj.setScore((subj.getScore() == null ? BigDecimal.ZERO : subj.getScore()).add(marks));
            } else if (row[7] == null) {
                subj.setUnattempted((subj.getUnattempted() == null ? 0 : subj.getUnattempted()) + 1);
            } else {
                subj.setIncorrect((subj.getIncorrect() == null ? 0 : subj.getIncorrect()) + 1);
            }

            subj.setMaxScore((subj.getMaxScore() == null ? BigDecimal.ZERO : subj.getMaxScore()).add(maxM));
            subjectMap.put(subjId, subj);
        }

        // Fetch subject names, set accuracy and avgTimePerQuestion per subject
        List<Long> subjectIds = new ArrayList<>(subjectMap.keySet());
        if (!subjectIds.isEmpty()) {
            List<Object[]> subjectNames = analyticsQueryRepository.getSubjectNames(subjectIds);
            Map<Long, String> subjectNameMap = new HashMap<>();
            for (Object[] sn : subjectNames) {
                subjectNameMap.put(((Number) sn[0]).longValue(), (String) sn[1]);
            }
            for (SubjectBreakdownDTO s : subjectMap.values()) {
                s.setSubjectName(subjectNameMap.getOrDefault(s.getSubjectId(), "Unknown"));

                int subAttempted = (s.getCorrect() == null ? 0 : s.getCorrect())
                        + (s.getIncorrect() == null ? 0 : s.getIncorrect());
                s.setAttempted(subAttempted);

                if (subAttempted > 0) {
                    s.setAccuracy(BigDecimal.valueOf(s.getCorrect() == null ? 0 : s.getCorrect())
                            .divide(BigDecimal.valueOf(subAttempted), 3, RoundingMode.HALF_UP));
                } else {
                    s.setAccuracy(BigDecimal.ZERO);
                }

                // avgTimePerQuestionSeconds per subject
                if (subAttempted > 0 && s.getTimeTakenSeconds() != null) {
                    s.setAvgTimePerQuestionSeconds(
                            BigDecimal.valueOf(s.getTimeTakenSeconds())
                                    .divide(BigDecimal.valueOf(subAttempted), 1, RoundingMode.HALF_UP));
                }
            }
        }

        List<SubjectBreakdownDTO> subjectList = new ArrayList<>(subjectMap.values());

        // ── STEP 5: Build difficulty distribution ────────────────────
        Map<String, DifficultyBreakdownDTO> diffMap = new LinkedHashMap<>();

        for (Object[] row : answers) {
            String diff    = (String) row[5];
            Boolean isCorr = row[7] != null && (Boolean) row[7];

            DifficultyBreakdownDTO d = diffMap.getOrDefault(diff, new DifficultyBreakdownDTO());
            d.setDifficulty(diff);
            d.setQuestions((d.getQuestions() == null ? 0 : d.getQuestions()) + 1);

            if (row[7] == null) {
                d.setUnattempted((d.getUnattempted() == null ? 0 : d.getUnattempted()) + 1);
            } else if (isCorr) {
                d.setCorrect((d.getCorrect() == null ? 0 : d.getCorrect()) + 1);
            } else {
                d.setIncorrect((d.getIncorrect() == null ? 0 : d.getIncorrect()) + 1);
            }

            diffMap.put(diff, d);
        }

        for (DifficultyBreakdownDTO d : diffMap.values()) {
            int dAttempted = (d.getCorrect() == null ? 0 : d.getCorrect())
                    + (d.getIncorrect() == null ? 0 : d.getIncorrect());
            if (dAttempted > 0) {
                d.setAccuracy(BigDecimal.valueOf(d.getCorrect() == null ? 0 : d.getCorrect())
                        .divide(BigDecimal.valueOf(dAttempted), 3, RoundingMode.HALF_UP));
            } else {
                d.setAccuracy(BigDecimal.ZERO);
            }
        }

        // Build flat difficultyDistribution object {easy, medium, hard}
        // Always send all 3 keys — send 0 if no questions of that difficulty
        DifficultyDistributionDTO diffDist = new DifficultyDistributionDTO();
        diffDist.setEasy(0);
        diffDist.setMedium(0);
        diffDist.setHard(0);
        for (DifficultyBreakdownDTO d : diffMap.values()) {
            if ("EASY".equals(d.getDifficulty()))   diffDist.setEasy(d.getQuestions());
            if ("MEDIUM".equals(d.getDifficulty())) diffDist.setMedium(d.getQuestions());
            if ("HARD".equals(d.getDifficulty()))   diffDist.setHard(d.getQuestions());
        }

        List<DifficultyBreakdownDTO> diffList = new ArrayList<>(diffMap.values());

        // ── STEP 6: Build subject time analysis ──────────────────────
        List<SubjectTimeDTO> subjectTimeList = new ArrayList<>();
        for (SubjectBreakdownDTO s : subjectList) {
            SubjectTimeDTO st = new SubjectTimeDTO();
            st.setSubject(s.getSubjectName());
            st.setTimeMinutes(s.getTimeTakenSeconds() != null ? s.getTimeTakenSeconds() / 60 : 0);
            subjectTimeList.add(st);
        }

        // ── STEP 7: Build accuracy analysis ──────────────────────────
        AccuracyAnalysisDTO accuracyAnalysis = new AccuracyAnalysisDTO();
        accuracyAnalysis.setSubjectAccuracy(new ArrayList<>(subjectList));
        accuracyAnalysis.setDifficultyAccuracy(new ArrayList<>(diffList));

        // ── STEP 8: Build chapter breakdown ──────────────────────────
        Map<Long, ChapterBreakdownDTO> chapterMap = new LinkedHashMap<>();

        Map<Long, String> subjectNameLookup = new HashMap<>();
        for (SubjectBreakdownDTO s : subjectList) {
            subjectNameLookup.put(s.getSubjectId(), s.getSubjectName());
        }

        for (Object[] row : answers) {
            Long subjId    = ((Number) row[2]).longValue();
            Long chapId    = ((Number) row[3]).longValue();
            Boolean isCorr = row[7] != null && (Boolean) row[7];

            ChapterBreakdownDTO ch = chapterMap.getOrDefault(chapId, new ChapterBreakdownDTO());
            ch.setChapterId(chapId);
            ch.setSubjectName(subjectNameLookup.getOrDefault(subjId, "Unknown"));
            ch.setTotal((ch.getTotal() == null ? 0 : ch.getTotal()) + 1);

            if (row[7] == null) {
                ch.setUnattempted((ch.getUnattempted() == null ? 0 : ch.getUnattempted()) + 1);
            } else if (isCorr) {
                ch.setCorrect((ch.getCorrect() == null ? 0 : ch.getCorrect()) + 1);
                ch.setAttempted((ch.getAttempted() == null ? 0 : ch.getAttempted()) + 1);
            } else {
                ch.setAttempted((ch.getAttempted() == null ? 0 : ch.getAttempted()) + 1);
            }

            chapterMap.put(chapId, ch);
        }

        // Fetch chapter names and build combined name: "SubjectName: ChapterName"
        List<Long> chapterIds = new ArrayList<>(chapterMap.keySet());
        if (!chapterIds.isEmpty()) {
            List<Object[]> chapterNames = analyticsQueryRepository.getChapterNames(chapterIds);
            for (Object[] cn : chapterNames) {
                Long chapId = ((Number) cn[0]).longValue();
                if (chapterMap.containsKey(chapId)) {
                    String chapterName = (String) cn[1];
                    ChapterBreakdownDTO ch = chapterMap.get(chapId);
                    ch.setChapterName(chapterName);
                    // combined name for frontend: "Physics: Kinematics"
                    ch.setName(ch.getSubjectName() + ": " + chapterName);
                }
            }
        }

        // Calculate accuracy per chapter
        for (ChapterBreakdownDTO ch : chapterMap.values()) {
            int chAttempted = ch.getAttempted() == null ? 0 : ch.getAttempted();
            if (chAttempted > 0) {
                ch.setAccuracy(BigDecimal.valueOf(ch.getCorrect() == null ? 0 : ch.getCorrect())
                        .divide(BigDecimal.valueOf(chAttempted), 3, RoundingMode.HALF_UP));
            } else {
                ch.setAccuracy(BigDecimal.ZERO);
            }
        }

        // ── STEP 9: Compute weak topics ───────────────────────────────
        List<ChapterBreakdownDTO> eligibleChapters = new ArrayList<>();
        for (ChapterBreakdownDTO ch : chapterMap.values()) {
            if (ch.getTotal() != null && ch.getTotal() >= 2) {
                eligibleChapters.add(ch);
            }
        }

        List<ChapterBreakdownDTO> weakSorted = new ArrayList<>(eligibleChapters);
        weakSorted.sort((a, b) -> {
            double accA = a.getAccuracy() != null ? a.getAccuracy().doubleValue() : 0;
            double accB = b.getAccuracy() != null ? b.getAccuracy().doubleValue() : 0;
            int unA = a.getUnattempted() == null ? 0 : a.getUnattempted();
            int unB = b.getUnattempted() == null ? 0 : b.getUnattempted();
            int totA = a.getTotal() == null ? 1 : a.getTotal();
            int totB = b.getTotal() == null ? 1 : b.getTotal();
            double weakA = (1 - accA) * 0.7 + ((double) unA / totA) * 0.3;
            double weakB = (1 - accB) * 0.7 + ((double) unB / totB) * 0.3;
            return Double.compare(weakB, weakA);
        });
        List<ChapterBreakdownDTO> weakTopics = weakSorted.size() >= 2
                ? new ArrayList<>(weakSorted.subList(0, 2))
                : new ArrayList<>(weakSorted);

        // ── STEP 10: Compute strong topics ───────────────────────────
        List<ChapterBreakdownDTO> strongSorted = new ArrayList<>(eligibleChapters);
        strongSorted.sort((a, b) -> {
            double accA = a.getAccuracy() != null ? a.getAccuracy().doubleValue() : 0;
            double accB = b.getAccuracy() != null ? b.getAccuracy().doubleValue() : 0;
            int attA = a.getAttempted() == null ? 0 : a.getAttempted();
            int attB = b.getAttempted() == null ? 0 : b.getAttempted();
            int totA = a.getTotal() == null ? 1 : a.getTotal();
            int totB = b.getTotal() == null ? 1 : b.getTotal();
            double strA = accA * 0.8 + ((double) attA / totA) * 0.2;
            double strB = accB * 0.8 + ((double) attB / totB) * 0.2;
            return Double.compare(strB, strA);
        });
        List<ChapterBreakdownDTO> strongTopics = strongSorted.size() >= 2
                ? new ArrayList<>(strongSorted.subList(0, 2))
                : new ArrayList<>(strongSorted);

        // ── STEP 11: Build availableSubjects ─────────────────────────
        // availableSubjects already built after STEP 3

        // ── STEP 12: Assemble final response ─────────────────────────
        TestReportResponse response = new TestReportResponse();
        response.setTest(testInfo);
        response.setSummary(summary);
        response.setSubjects(subjectList);
        response.setDifficultyDistribution(diffDist);
        response.setAccuracyAnalysis(accuracyAnalysis);
        response.setSubjectTimeAnalysis(subjectTimeList);
        response.setWeakTopics(weakTopics);
        response.setStrongTopics(strongTopics);
        response.setAvailableSubjects(availableSubjects);

        return response;
    }
}