package com.interactive_learning_portal.backend.performanceanalytics.controller;

import com.interactive_learning_portal.backend.performanceanalytics.service.AnalyticsGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsTriggerController {

    private final AnalyticsGeneratorService analyticsGeneratorService;

    @PostMapping("/generate/{attemptId}")
    public ResponseEntity<Map<String, Object>> generateAnalytics(@PathVariable Long attemptId) {
        analyticsGeneratorService.generateForAttempt(attemptId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "attemptId", attemptId,
                "message", "Analytics generated successfully"
        ));
    }
}
