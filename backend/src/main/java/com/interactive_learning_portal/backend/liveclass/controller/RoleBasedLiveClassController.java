/**
 * Author: B Tejaswini
// Feature: Liveclass module component
 * Description: Handles live class CRUD and student join/leave APIs.
 */

package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.LiveClassDetailsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassRecordingResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassSummaryResponse;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizScoreResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.security.TeacherAuthGuard;
import com.interactive_learning_portal.backend.liveclass.service.AttendanceService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassRecordingService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassService;
import com.interactive_learning_portal.backend.liveclass.service.QuizAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@CrossOrigin
public class RoleBasedLiveClassController {

// Section: Fields and dependencies

    private final LiveClassService service;
    private final LiveClassRecordingService recordingService;
    private final AttendanceService attendanceService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;
    private final QuizAttemptService quizAttemptService;
    private final StudentRepository studentRepository;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveClassService service, LiveClassRecordingService recordingService, AttendanceService attendanceService, QuizAttemptService quizAttemptService, StudentRepository studentRepository, TeacherAuthGuard teacherAuthGuard, StudentAuthGuard studentAuthGuard
 * Output: Instance of class
 */
    public RoleBasedLiveClassController(LiveClassService service,
                                        LiveClassRecordingService recordingService,
                                        AttendanceService attendanceService,
                                        QuizAttemptService quizAttemptService,
                                        StudentRepository studentRepository,
                                        TeacherAuthGuard teacherAuthGuard,
                                        StudentAuthGuard studentAuthGuard) {
        this.service = service;
        this.recordingService = recordingService;
        this.attendanceService = attendanceService;
        this.quizAttemptService = quizAttemptService;
        this.studentRepository = studentRepository;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
    }

    // Teacher create/update/delete aliases
/**
 * Purpose: Handles create instant.
 * Inputs: LiveClass liveClass, HttpServletRequest request
 * Output: LiveClass
 */
    @PostMapping("/api/teacher/live-classes/instant")
    public LiveClass teacherCreateInstant(@RequestBody LiveClass liveClass,
                                          HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.createInstantMeeting(liveClass);
    }

/**
 * Purpose: Handles schedule.
 * Inputs: LiveClass liveClass, HttpServletRequest request
 * Output: LiveClass
 */
    @PostMapping("/api/teacher/live-classes/schedule")
    public LiveClass teacherSchedule(@RequestBody LiveClass liveClass,
                                     HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.scheduleMeeting(liveClass);
    }

/**
 * Purpose: Handles start.
 * Inputs: Long id, HttpServletRequest request
 * Output: LiveClass
 */
    @PutMapping("/api/teacher/live-classes/{id}/start")
    public LiveClass teacherStart(@PathVariable Long id,
                                  HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.startMeeting(id);
    }

/**
 * Purpose: Handles end.
 * Inputs: Long id, HttpServletRequest request
 * Output: LiveClass
 */
    @PutMapping("/api/teacher/live-classes/{id}/end")
    public LiveClass teacherEnd(@PathVariable Long id,
                                HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.endMeeting(id);
    }

/**
 * Purpose: Handles edit.
 * Inputs: Long id, LiveClass liveClass, HttpServletRequest request
 * Output: ResponseEntity<?>
 */
    @PutMapping({"/api/teacher/live-classes/{id}", "/api/teacher/live-classes/{id}/edit"})
    public ResponseEntity<?> teacherEdit(@PathVariable Long id,
                                         @RequestBody LiveClass liveClass,
                                         HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return ResponseEntity.ok(service.updateMeeting(id, liveClass));
    }

/**
 * Purpose: Handles delete.
 * Inputs: Long id, HttpServletRequest request
 * Output: ResponseEntity<String>
 */
    @DeleteMapping("/api/teacher/live-classes/{id}")
    public ResponseEntity<String> teacherDelete(@PathVariable Long id,
                                                HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        service.deleteScheduledLiveClass(id);
        return ResponseEntity.ok("Live class deleted successfully");
    }

    // Student join alias
/**
 * Purpose: Handles join.
 * Inputs: Long id, Long studentId, HttpServletRequest request
 * Output: LiveClass
 */
    @PostMapping("/api/student/live-classes/{id}/join")
    public LiveClass studentJoin(@PathVariable Long id,
                                 @RequestParam(required = false) Long studentId,
                                 HttpServletRequest request) {
        User user = studentAuthGuard.requireStudent(request);
        Long resolvedId = resolveStudentId(user, studentId);
        if (resolvedId == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Student profile not found. Pass studentId as query param.");
        }
        return service.joinAsStudent(id, resolvedId);
    }

/**
 * Purpose: Handles leave.
 * Inputs: Long id, Long studentId, HttpServletRequest request
 * Output: LiveClass
 */
    @PostMapping("/api/student/live-classes/{id}/leave")
    public LiveClass studentLeave(@PathVariable Long id,
                                  @RequestParam(required = false) Long studentId,
                                  HttpServletRequest request) {
        User user = studentAuthGuard.requireStudent(request);
        Long resolvedId = resolveStudentId(user, studentId);
        if (resolvedId == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Student profile not found. Pass studentId as query param.");
        }
        attendanceService.trackLeave(id, resolvedId);
        return service.getById(id);
    }

/**
 * Purpose: Resolves the student id for a request based on the authenticated user.
 * Inputs: User user, Long studentId
 * Output: Long
 */
    private Long resolveStudentId(User user, Long studentId) {
        try {
            Long resolved = studentRepository.findByUserId(user.getId())
                    .map(student -> student.getId())
                    .orElse(null);
            if (resolved != null) {
                return resolved;
            }
        } catch (Exception ex) {
            // Ignore lookup errors and fall back to request param.
        }
        if (studentId != null && studentId > 0) {
            return studentId;
        }
        return null;
    }

    // Generic read endpoints
/**
 * Purpose: Gets all.
 * Inputs: int page, int size
 * Output: List<LiveClass>
 */
    @GetMapping("/api/live-classes")
    public List<LiveClass> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.getAll(service.latestPage(page, size));
    }

/**
 * Purpose: Gets by id.
 * Inputs: Long id
 * Output: LiveClass
 */
    @GetMapping("/api/live-classes/{id}")
    public LiveClass getById(@PathVariable Long id) {
        return service.getById(id);
    }

/**
 * Purpose: Gets upcoming generic.
 * Inputs: int page, int size
 * Output: List<LiveClass>
 */
    @GetMapping("/api/live-classes/upcoming")
    public List<LiveClass> getUpcomingGeneric(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.getUpcoming(service.latestPage(page, size));
    }

/**
 * Purpose: Gets ongoing generic.
 * Inputs: int page, int size
 * Output: List<LiveClass>
 */
    @GetMapping("/api/live-classes/ongoing")
    public List<LiveClass> getOngoingGeneric(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.getOngoing(service.latestPage(page, size));
    }

/**
 * Purpose: Gets completed generic.
 * Inputs: int page, int size
 * Output: List<LiveClass>
 */
    @GetMapping("/api/live-classes/completed")
    public List<LiveClass> getCompletedGeneric(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.getCompleted(service.latestPage(page, size));
    }

/**
 * Purpose: Gets session details.
 * Inputs: Long id
 * Output: LiveClassDetailsResponse
 */
    @GetMapping("/api/live-classes/{id}/details")
    public LiveClassDetailsResponse getSessionDetails(@PathVariable Long id) {
        return service.getSessionDetails(id);
    }

/**
 * Purpose: Gets session summaries.
 * Inputs: LiveClassStatus status, HttpServletRequest request
 * Output: List<LiveClassSummaryResponse>
 */
    @GetMapping({"/api/teacher/live-classes/summaries", "/api/student/live-classes/summaries"})
    public List<LiveClassSummaryResponse> getSessionSummaries(
            @RequestParam(required = false) LiveClassStatus status,
            HttpServletRequest request
    ) {
        String path = request.getServletPath();
        if (path.startsWith("/api/teacher/")) {
            teacherAuthGuard.requireTeacher(request);
        } else if (path.startsWith("/api/student/")) {
            studentAuthGuard.requireStudent(request);
        }
        return service.getSessionSummaries(status);
    }

/**
 * Purpose: Gets lookups.
 * Inputs: List<Long> teacherIds, List<Long> courseIds, List<Long> subjectIds, HttpServletRequest request
 * Output: LiveClassLookupResponse
 */
    @GetMapping({"/api/teacher/live-classes/lookups", "/api/student/live-classes/lookups"})
    public LiveClassLookupResponse getLookups(
            @RequestParam(required = false) List<Long> teacherIds,
            @RequestParam(required = false) List<Long> courseIds,
            @RequestParam(required = false) List<Long> subjectIds,
            HttpServletRequest request
    ) {
        String path = request.getServletPath();
        if (path.startsWith("/api/teacher/")) {
            teacherAuthGuard.requireTeacher(request);
        } else if (path.startsWith("/api/student/")) {
            studentAuthGuard.requireStudent(request);
        }
        return service.getLookupData(teacherIds, courseIds, subjectIds);
    }

/**
 * Purpose: Handles quiz scores disabled.
 * Inputs: Long id, HttpServletRequest request
 * Output: ResponseEntity<String>
 */
    @GetMapping("/api/teacher/live-classes/{id}/quiz-scores")
    public ResponseEntity<String> teacherQuizScoresDisabled(@PathVariable Long id,
                                                            HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Teacher quiz scores are disabled. Students can view their own scores.");
    }

/**
 * Purpose: Gets student quiz score.
 * Inputs: Long id, Long studentId, HttpServletRequest request
 * Output: QuizScoreResponse
 */
    @GetMapping("/api/student/live-classes/{id}/quiz-score")
    public QuizScoreResponse getStudentQuizScore(@PathVariable Long id,
                                                 @RequestParam(required = false) Long studentId,
                                                 HttpServletRequest request) {
        try {
            User user = studentAuthGuard.requireStudent(request);
            if (studentId == null) {
                try {
                    studentId = studentRepository.findByUserId(user.getId())
                            .map(student -> student.getId())
                            .orElse(null);
                } catch (Exception ex) {
                    studentId = null;
                }
            }
            if (studentId == null) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "Student profile not found. Pass studentId as query param.");
            }
            return quizAttemptService.getScoreForStudent(id, studentId);
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            QuizScoreResponse fallback = new QuizScoreResponse();
            fallback.setLiveClassId(id);
            fallback.setStudentId(studentId);
            fallback.setScore(0);
            fallback.setTotalMarks(0);
            fallback.setPercentage(0.0);
            return fallback;
        }
    }

    // Recordings role split
/**
 * Purpose: Handles upload recording.
 * Inputs: Long id, MultipartFile file, Integer durationSeconds, HttpServletRequest request
 * Output: LiveClassRecordingResponse
 */
    @PostMapping(value = "/api/teacher/live-classes/{id}/recordings", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LiveClassRecordingResponse teacherUploadRecording(@PathVariable Long id,
                                                             @RequestPart("file") MultipartFile file,
                                                             @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds,
                                                             HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return recordingService.upload(id, file, durationSeconds);
    }

/**
 * Purpose: Handles list recordings.
 * Inputs: Long id, HttpServletRequest request
 * Output: List<LiveClassRecordingResponse>
 */
    @GetMapping("/api/student/live-classes/{id}/recordings")
    public List<LiveClassRecordingResponse> studentListRecordings(@PathVariable Long id,
                                                                  HttpServletRequest request) {
        studentAuthGuard.requireStudent(request);
        return recordingService.listByClass(id);
    }

/**
 * Purpose: Handles stream recording.
 * Inputs: Long recordingId, HttpServletRequest request
 * Output: ResponseEntity<byte[]>
 */
    @GetMapping("/api/student/live-classes/recordings/{recordingId}/stream")
    public ResponseEntity<byte[]> studentStreamRecording(@PathVariable Long recordingId,
                                                         HttpServletRequest request) {
        studentAuthGuard.requireStudent(request);
        var recording = recordingService.getRecordingEntity(recordingId);
        String contentType = recording.getContentType() != null ? recording.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDisposition(ContentDisposition.inline().filename(recording.getFileName()).build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(recording.getData());
    }
}
