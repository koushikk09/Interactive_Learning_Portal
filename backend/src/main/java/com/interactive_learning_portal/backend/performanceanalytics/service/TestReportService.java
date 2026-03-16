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

    // Main method — called by controller
    // attemptId: which attempt to show report for
    // subjectId: optional filter, null = show all subjects
    public TestReportResponse getTestReport(Long attemptId, Long subjectId) {

        // ── STEP 1: Fetch test metadata ──────────────────────────────
        Object[] meta = analyticsQueryRepository.getTestMetadata(attemptId);
        if (meta == null) {
            throw new RuntimeException("Attempt not found: " + attemptId);
        }

        // Build testInfo block from metadata query result
        // Column order matches SELECT in getTestMetadata()
        TestInfoDTO testInfo = new TestInfoDTO();
        testInfo.setAttemptId(((Number) meta[0]).longValue());
        testInfo.setTestId(((Number) meta[1]).longValue());
        testInfo.setTestName((String) meta[2]);
        testInfo.setExamId(((Number) meta[3]).longValue());
        testInfo.setExamName((String) meta[4]);
        testInfo.setCourseId(((Number) meta[5]).longValue());
        testInfo.setCourseName((String) meta[6]);
        testInfo.setSubmittedAt(meta[8] != null ? meta[8].toString() : null); // end_time
        testInfo.setDurationMinutes(meta[10] != null ? ((Number) meta[10]).intValue() : null);

        // ── STEP 2: Fetch rank data from test_reports table ──────────
        Optional<TestReport> testReportOpt = testReportRepository.findByAttemptId(attemptId);

        // Build summary block
        SummaryDTO summary = new SummaryDTO();
        summary.setScore(meta[11] != null ? new BigDecimal(meta[11].toString()) : BigDecimal.ZERO);
        summary.setMaxScore(meta[12] != null ? new BigDecimal(meta[12].toString()) : BigDecimal.ZERO);
        summary.setPercentage(meta[13] != null ? new BigDecimal(meta[13].toString()) : BigDecimal.ZERO);
        summary.setAttempted(meta[14] != null ? ((Number) meta[14]).intValue() : 0);
        summary.setCorrect(meta[15] != null ? ((Number) meta[15]).intValue() : 0);
        summary.setIncorrect(meta[16] != null ? ((Number) meta[16]).intValue() : 0);
        summary.setUnattempted(meta[17] != null ? ((Number) meta[17]).intValue() : 0);
        summary.setTotalQuestions(meta[18] != null ? ((Number) meta[18]).intValue() : 0);
        summary.setTimeTakenSeconds(meta[9] != null ? ((Number) meta[9]).intValue() : 0);

        // Rank fields — null if rank job hasn't run yet
        if (testReportOpt.isPresent()) {
            TestReport tr = testReportOpt.get();
            summary.setRank(tr.getRankPosition());
            summary.setPercentile(tr.getPercentile());
            summary.setTotalStudentsAppeared(tr.getTotalStudents());
        }

        // Accuracy = correct / attempted (avoid divide by zero)
        int attempted = summary.getAttempted() != null ? summary.getAttempted() : 0;
        int correct = summary.getCorrect() != null ? summary.getCorrect() : 0;
        if (attempted > 0) {
            BigDecimal accuracy = BigDecimal.valueOf(correct)
                    .divide(BigDecimal.valueOf(attempted), 2, RoundingMode.HALF_UP);
            summary.setAccuracy(accuracy);
        } else {
            summary.setAccuracy(BigDecimal.ZERO);
        }

        // Avg time per question
        int totalQuestions = summary.getTotalQuestions() != null ? summary.getTotalQuestions() : 0;
        int timeTaken = summary.getTimeTakenSeconds() != null ? summary.getTimeTakenSeconds() : 0;
        if (totalQuestions > 0) {
            BigDecimal avgTime = BigDecimal.valueOf(timeTaken)
                    .divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP);
            summary.setAvgTimePerQuestionSeconds(avgTime);
        }

        // ── STEP 3: Fetch all answers with question metadata ─────────
        List<Object[]> answers = analyticsQueryRepository.getAnswersWithQuestions(attemptId, subjectId);

        // ── STEP 4: Build subject breakdown ──────────────────────────
        // Group answers by subjectId
        Map<Long, SubjectBreakdownDTO> subjectMap = new LinkedHashMap<>();
        Set<Long> chapterIdSet = new LinkedHashSet<>();

        for (Object[] row : answers) {
            // Column order matches SELECT in getAnswersWithQuestions()
            Long subjId     = ((Number) row[2]).longValue();
            Long chapId     = ((Number) row[3]).longValue();
            String diff     = (String) row[5];
            Boolean isCorr  = row[7] != null && (Boolean) row[7];
            BigDecimal marks = row[8] != null ? new BigDecimal(row[8].toString()) : BigDecimal.ZERO;
            BigDecimal maxM  = row[9] != null ? new BigDecimal(row[9].toString()) : BigDecimal.ZERO;
            int timeSpent   = row[10] != null ? ((Number) row[10]).intValue() : 0;

            chapterIdSet.add(chapId);

            // Get or create subject entry
            SubjectBreakdownDTO subj = subjectMap.getOrDefault(subjId, new SubjectBreakdownDTO());
            subj.setSubjectId(subjId);
            subj.setQuestions((subj.getQuestions() == null ? 0 : subj.getQuestions()) + 1);
            subj.setTimeTakenSeconds((subj.getTimeTakenSeconds() == null ? 0 : subj.getTimeTakenSeconds()) + timeSpent);

            if (isCorr) {
                subj.setCorrect((subj.getCorrect() == null ? 0 : subj.getCorrect()) + 1);
                subj.setScore((subj.getScore() == null ? BigDecimal.ZERO : subj.getScore()).add(marks));
            } else if (row[7] == null) {
                // null is_correct = unattempted/skipped
                subj.setUnattempted((subj.getUnattempted() == null ? 0 : subj.getUnattempted()) + 1);
            } else {
                subj.setIncorrect((subj.getIncorrect() == null ? 0 : subj.getIncorrect()) + 1);
            }

            subj.setMaxScore((subj.getMaxScore() == null ? BigDecimal.ZERO : subj.getMaxScore()).add(maxM));
            subjectMap.put(subjId, subj);
        }

        // Fetch subject names and set them
        List<Long> subjectIds = new ArrayList<>(subjectMap.keySet());
        if (!subjectIds.isEmpty()) {
            List<Object[]> subjectNames = analyticsQueryRepository.getSubjectNames(subjectIds);
            Map<Long, String> subjectNameMap = new HashMap<>();
            for (Object[] sn : subjectNames) {
                subjectNameMap.put(((Number) sn[0]).longValue(), (String) sn[1]);
            }
            for (SubjectBreakdownDTO s : subjectMap.values()) {
                s.setSubjectName(subjectNameMap.getOrDefault(s.getSubjectId(), "Unknown"));
                // Calculate attempted and accuracy per subject
                int subAttempted = (s.getCorrect() == null ? 0 : s.getCorrect())
                        + (s.getIncorrect() == null ? 0 : s.getIncorrect());
                s.setAttempted(subAttempted);
                if (subAttempted > 0) {
                    s.setAccuracy(BigDecimal.valueOf(s.getCorrect() == null ? 0 : s.getCorrect())
                            .divide(BigDecimal.valueOf(subAttempted), 2, RoundingMode.HALF_UP));
                } else {
                    s.setAccuracy(BigDecimal.ZERO);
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

        // Calculate accuracy per difficulty
        for (DifficultyBreakdownDTO d : diffMap.values()) {
            int dAttempted = (d.getCorrect() == null ? 0 : d.getCorrect())
                    + (d.getIncorrect() == null ? 0 : d.getIncorrect());
            if (dAttempted > 0) {
                d.setAccuracy(BigDecimal.valueOf(d.getCorrect() == null ? 0 : d.getCorrect())
                        .divide(BigDecimal.valueOf(dAttempted), 2, RoundingMode.HALF_UP));
            } else {
                d.setAccuracy(BigDecimal.ZERO);
            }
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
        accuracyAnalysis.setSubjectAccuracy(subjectList);
        accuracyAnalysis.setDifficultyAccuracy(diffList);

        // ── STEP 8: Build chapter breakdown ──────────────────────────
        Map<Long, ChapterBreakdownDTO> chapterMap = new LinkedHashMap<>();

        // Build subject name lookup for chapters
        Map<Long, String> subjectNameLookup = new HashMap<>();
        for (SubjectBreakdownDTO s : subjectList) {
            subjectNameLookup.put(s.getSubjectId(), s.getSubjectName());
        }

        for (Object[] row : answers) {
            Long subjId  = ((Number) row[2]).longValue();
            Long chapId  = ((Number) row[3]).longValue();
            Boolean isCorr = row[7] != null && (Boolean) row[7];

            ChapterBreakdownDTO ch = chapterMap.getOrDefault(chapId, new ChapterBreakdownDTO());
            ch.setChapterId(chapId);
            ch.setSubjectName(subjectNameLookup.getOrDefault(subjId, "Unknown"));
            ch.setTotalQuestions((ch.getTotalQuestions() == null ? 0 : ch.getTotalQuestions()) + 1);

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

        // Fetch chapter names
        List<Long> chapterIds = new ArrayList<>(chapterMap.keySet());
        if (!chapterIds.isEmpty()) {
            List<Object[]> chapterNames = analyticsQueryRepository.getChapterNames(chapterIds);
            for (Object[] cn : chapterNames) {
                Long chapId = ((Number) cn[0]).longValue();
                if (chapterMap.containsKey(chapId)) {
                    chapterMap.get(chapId).setChapterName((String) cn[1]);
                }
            }
        }

        // Calculate accuracy per chapter
        for (ChapterBreakdownDTO ch : chapterMap.values()) {
            int chAttempted = ch.getAttempted() == null ? 0 : ch.getAttempted();
            if (chAttempted > 0) {
                ch.setAccuracy(BigDecimal.valueOf(ch.getCorrect() == null ? 0 : ch.getCorrect())
                        .divide(BigDecimal.valueOf(chAttempted), 2, RoundingMode.HALF_UP));
            } else {
                ch.setAccuracy(BigDecimal.ZERO);
            }
        }

        // ── STEP 9: Compute weak chapters ────────────────────────────
        List<ChapterBreakdownDTO> weakChapters = new ArrayList<>();
        List<ChapterBreakdownDTO> eligibleChapters = new ArrayList<>();

        for (ChapterBreakdownDTO ch : chapterMap.values()) {
            // Ignore chapters with only 1 question
            if (ch.getTotalQuestions() != null && ch.getTotalQuestions() >= 2) {
                eligibleChapters.add(ch);
            }
        }

        // weaknessScore = (1 - accuracy) * 0.7 + unattemptRate * 0.3
        eligibleChapters.sort((a, b) -> {
            double accA = a.getAccuracy() != null ? a.getAccuracy().doubleValue() : 0;
            double accB = b.getAccuracy() != null ? b.getAccuracy().doubleValue() : 0;
            int unA = a.getUnattempted() == null ? 0 : a.getUnattempted();
            int unB = b.getUnattempted() == null ? 0 : b.getUnattempted();
            int totA = a.getTotalQuestions() == null ? 1 : a.getTotalQuestions();
            int totB = b.getTotalQuestions() == null ? 1 : b.getTotalQuestions();

            double weakA = (1 - accA) * 0.7 + ((double) unA / totA) * 0.3;
            double weakB = (1 - accB) * 0.7 + ((double) unB / totB) * 0.3;
            return Double.compare(weakB, weakA); // DESC
        });

        weakChapters = eligibleChapters.size() >= 2
                ? eligibleChapters.subList(0, 2)
                : new ArrayList<>(eligibleChapters);

        // ── STEP 10: Compute strong chapters ─────────────────────────
        // strengthScore = accuracy * 0.8 + attemptRate * 0.2
        eligibleChapters.sort((a, b) -> {
            double accA = a.getAccuracy() != null ? a.getAccuracy().doubleValue() : 0;
            double accB = b.getAccuracy() != null ? b.getAccuracy().doubleValue() : 0;
            int attA = a.getAttempted() == null ? 0 : a.getAttempted();
            int attB = b.getAttempted() == null ? 0 : b.getAttempted();
            int totA = a.getTotalQuestions() == null ? 1 : a.getTotalQuestions();
            int totB = b.getTotalQuestions() == null ? 1 : b.getTotalQuestions();

            double strA = accA * 0.8 + ((double) attA / totA) * 0.2;
            double strB = accB * 0.8 + ((double) attB / totB) * 0.2;
            return Double.compare(strB, strA); // DESC
        });

        List<ChapterBreakdownDTO> strongChapters = eligibleChapters.size() >= 2
                ? eligibleChapters.subList(0, 2)
                : new ArrayList<>(eligibleChapters);

        // ── STEP 11: Build availableSubjects list ─────────────────────
        // Always starts with ALL, then subject names
        List<String> availableSubjects = new ArrayList<>();
        availableSubjects.add("ALL");
        for (SubjectBreakdownDTO s : subjectList) {
            if (s.getSubjectName() != null) {
                availableSubjects.add(s.getSubjectName());
            }
        }

        // ── STEP 12: Assemble final response ─────────────────────────
        TestReportResponse response = new TestReportResponse();
        response.setTestInfo(testInfo);
        response.setSummary(summary);
        response.setSubjects(subjectList);
        response.setDifficultyDistribution(diffList);
        response.setAccuracyAnalysis(accuracyAnalysis);
        response.setSubjectTimeAnalysis(subjectTimeList);
        response.setWeakChapters(weakChapters);
        response.setStrongChapters(strongChapters);
        response.setAvailableSubjects(availableSubjects);

        return response;
    }
}