package com.interactive_learning_portal.backend.doubtbot.scheduler;

import com.interactive_learning_portal.backend.doubtbot.service.DoubtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DoubtCleanupScheduler {

    private final DoubtService doubtService;

    // Run at 2 AM every day
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupResolvedDoubts() {
        log.info("Starting scheduled cleanup of resolved doubts older than 7 days");
        int deletedCount = doubtService.deleteOldResolvedDoubts();
        log.info("Completed cleanup. Deleted {} doubts", deletedCount);
    }
}