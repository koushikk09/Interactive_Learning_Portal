package com.interactive_learning_portal.backend.performanceanalytics.controller;
// Author : Sanjay Patendla
// description : GET API test-report : Student mock test analytics
import com.interactive_learning_portal.backend.performanceanalytics.dto.response.TestReportResponse;
import com.interactive_learning_portal.backend.performanceanalytics.service.TestReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
public class TestReportController {

    @Autowired
    private TestReportService testReportService;

    // Main endpoint — returns full test report for a given attempt
    // Optional ?subjectId=1 filter — if not provided, returns all subjects
    @GetMapping("/test-report/{attemptId}")
    public ResponseEntity<?> getTestReport(
            @PathVariable Long attemptId,
            @RequestParam(required = false) Long subjectId) {

        try {
            TestReportResponse response = testReportService.getTestReport(attemptId, subjectId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Attempt not found
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            // Unexpected error
            return ResponseEntity.status(500).body("Something went wrong: " + e.getMessage());
        }
    }
}