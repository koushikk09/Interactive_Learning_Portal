package com.interactive_learning_portal.backend.performanceanalytics.controller;

import com.interactive_learning_portal.backend.authnotes.entity.Parent;
import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.ParentRepository;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2.EnrollmentsResponseDTO;
import com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2.LeaderboardResponseDTO;
import com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2.StudentOverallResponse;
import com.interactive_learning_portal.backend.performanceanalytics.service.StudentAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/analytics/student")
@RequiredArgsConstructor
public class StudentAnalyticsController {

    private final StudentAnalyticsService studentAnalyticsService;
    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;

    @GetMapping("/enrollments")
    public ResponseEntity<EnrollmentsResponseDTO> getEnrollments(
            @RequestParam(required = false) Long studentId) {

        Student student = resolveStudent(studentId);
        EnrollmentsResponseDTO response = studentAnalyticsService.getEnrollments(
                student.getId(),
                student.getUser().getFullName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/overall")
    public ResponseEntity<StudentOverallResponse> getOverallAnalytics(
            @RequestParam(required = false) Long studentId,
            @RequestParam Long courseId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(defaultValue = "5") int last) {

        if (last <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "`last` must be greater than 0");
        }

        Student student = resolveStudent(studentId);
        StudentOverallResponse response = studentAnalyticsService.getOverallAnalytics(
                student.getId(),
                student.getUser().getFullName(),
                courseId,
                subjectId,
                last);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<LeaderboardResponseDTO> getLeaderboard(
            @RequestParam(required = false) Long studentId,
            @RequestParam Long courseId) {

        Student student = resolveStudent(studentId);
        LeaderboardResponseDTO response = studentAnalyticsService.getLeaderboard(student.getId(), courseId);
        return ResponseEntity.ok(response);
    }

    private Student resolveStudent(Long requestedStudentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.startsWith("ROLE_") ? authority.substring(5) : authority)
                .filter(authority -> "STUDENT".equals(authority) || "PARENT".equals(authority))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only STUDENT or PARENT can access student analytics"));

        if ("STUDENT".equals(role)) {
            return studentRepository.findByUserId(userDetails.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Student profile not found for authenticated user"));
        }

        if (requestedStudentId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "`studentId` is required for parent access");
        }

        Parent parent = parentRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Parent profile not found for authenticated user"));

        Student student = studentRepository.findByIdWithUser(requestedStudentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        studentAnalyticsService.validateStudentAccess(student.getId(), role, parent.getId());
        return student;
    }
}
