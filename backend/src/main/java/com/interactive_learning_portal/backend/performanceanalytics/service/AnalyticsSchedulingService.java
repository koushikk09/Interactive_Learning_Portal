package com.interactive_learning_portal.backend.performanceanalytics.service;

import com.interactive_learning_portal.backend.performanceanalytics.repository.AnalyticsQueryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsSchedulingService {

    private final AnalyticsQueryRepository analyticsQueryRepository;
    private final AnalyticsGeneratorService analyticsGeneratorService;

    @Scheduled(fixedDelay = 300000)
    public void generateAnalyticsForCompletedTests() {
        List<Long> testIds = analyticsQueryRepository.getCompletedTestIdsPendingAnalytics();
        if (testIds.isEmpty()) {
            return;
        }

        for (Long testId : testIds) {
            try {
                int processedAttempts = analyticsGeneratorService.generateForTest(testId);
                log.info("Generated analytics for test {} across {} attempts", testId, processedAttempts);
            } catch (Exception ex) {
                log.error("Failed to generate analytics for completed test {}", testId, ex);
            }
        }
    }
}
