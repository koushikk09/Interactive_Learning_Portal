/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Student-facing SME test endpoints.
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.testgeneration.dto.SmeStudentTestSummaryView;
import com.interactive_learning_portal.backend.testgeneration.dto.StudentSmeTestLaunchResponse;
import com.interactive_learning_portal.backend.testgeneration.service.SmeTestService;

@RestController
@RequestMapping("/api/student/sme")
public class StudentSmeTestController {

    private final SmeTestService testService;

    public StudentSmeTestController(SmeTestService testService) {
        this.testService = testService;
    }

    @GetMapping("/tests")
    public List<SmeStudentTestSummaryView> listVisibleTests() {
        return testService.listStudentVisibleTests();
    }

    @GetMapping("/tests/{testId}")
    public ResponseEntity<SmeStudentTestSummaryView> getVisibleTest(@PathVariable Long testId) {
        return ResponseEntity.ok(testService.getStudentVisibleTest(testId));
    }

    @PostMapping("/tests/{testId}/start")
    public ResponseEntity<StudentSmeTestLaunchResponse> launchTest(
            @PathVariable Long testId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long studentId = userDetails == null ? null : userDetails.getId();
        return ResponseEntity.ok(testService.launchStudentTest(testId, studentId));
    }
}
