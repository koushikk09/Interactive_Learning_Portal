package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.LiveClassDetailsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassRecordingResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassSummaryResponse;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClassRecording;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.security.TeacherAuthGuard;
import com.interactive_learning_portal.backend.liveclass.service.AttendanceService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassRecordingService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@CrossOrigin
public class RoleBasedLiveClassController {

    private final LiveClassService service;
    private final LiveClassRecordingService recordingService;
    private final AttendanceService attendanceService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;
    private final StudentRepository studentRepository;

    public RoleBasedLiveClassController(LiveClassService service,
                                        LiveClassRecordingService recordingService,
                                        AttendanceService attendanceService,
                                        StudentRepository studentRepository,
                                        TeacherAuthGuard teacherAuthGuard,
                                        StudentAuthGuard studentAuthGuard) {
        this.service = service;
        this.recordingService = recordingService;
        this.attendanceService = attendanceService;
        this.studentRepository = studentRepository;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
    }

    @GetMapping("/api/teacher/zego/token")
    public java.util.Map<String, Object> issueTeacherZegoToken(@RequestParam("classId") Long classId,
                                                               @RequestParam("roomId") String roomId,
                                                               @RequestParam("userId") String userId,
                                                               @RequestParam("userName") String userName,
                                                               HttpServletRequest request) {
        User actor = teacherAuthGuard.requireTeacher(request);
        return service.issueZegoRoomAccess(classId, roomId, userId, userName, "teacher", actor.getId(), "teacher");
    }

    @GetMapping("/api/student/zego/token")
    public java.util.Map<String, Object> issueStudentZegoToken(@RequestParam("classId") Long classId,
                                                               @RequestParam("roomId") String roomId,
                                                               @RequestParam("userId") String userId,
                                                               @RequestParam("userName") String userName,
                                                               HttpServletRequest request) {
        User actor = studentAuthGuard.requireStudent(request);
        return service.issueZegoRoomAccess(classId, roomId, userId, userName, "student", actor.getId(), "student");
    }

    @GetMapping("/api/zego/health")
    public java.util.Map<String, Object> getZegoHealth() {
        return service.getZegoHealth();
    }

    // Teacher create/update/delete aliases
    @PostMapping("/api/teacher/live-classes/instant")
    public LiveClass teacherCreateInstant(@RequestBody LiveClass liveClass,
                                          HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.createInstantMeeting(liveClass);
    }

    @PostMapping("/api/teacher/live-classes/schedule")
    public LiveClass teacherSchedule(@RequestBody LiveClass liveClass,
                                     HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.scheduleMeeting(liveClass);
    }

    @PutMapping("/api/teacher/live-classes/{id}/start")
    public LiveClass teacherStart(@PathVariable("id") Long id,
                                  HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.startMeeting(id);
    }

    @PutMapping("/api/teacher/live-classes/{id}/end")
    public LiveClass teacherEnd(@PathVariable("id") Long id,
                                HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return service.endMeeting(id);
    }

    @PutMapping({"/api/teacher/live-classes/{id}", "/api/teacher/live-classes/{id}/edit"})
    public ResponseEntity<?> teacherEdit(@PathVariable("id") Long id,
                                         @RequestBody LiveClass liveClass,
                                         HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return ResponseEntity.ok(service.updateMeeting(id, liveClass));
    }

    @DeleteMapping("/api/teacher/live-classes/{id}")
    public ResponseEntity<String> teacherDelete(@PathVariable("id") Long id,
                                                HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        service.deleteScheduledLiveClass(id);
        return ResponseEntity.ok("Live class deleted successfully");
    }

    // Student join alias
    @PostMapping("/api/student/live-classes/{id}/join")
    public LiveClass studentJoin(@PathVariable("id") Long id,
                                 @RequestParam(value = "studentId", required = false) Long studentId,
                                 HttpServletRequest request) {
        User actor = studentAuthGuard.requireStudent(request);
        Long resolvedStudentId = studentId;
        if (resolvedStudentId == null || resolvedStudentId <= 0) {
            resolvedStudentId = studentRepository.findByUserId(actor.getId())
                    .map(student -> student.getId())
                    .orElse(null);
        }
        if (resolvedStudentId == null) {
            return service.joinAsStudent(id, null);
        }
        return service.joinAsStudent(id, resolvedStudentId);
    }

    @PostMapping("/api/student/live-classes/{id}/leave")
    public LiveClass studentLeave(@PathVariable("id") Long id,
                                  @RequestParam(value = "studentId", required = false) Long studentId,
                                  HttpServletRequest request) {
        User actor = studentAuthGuard.requireStudent(request);
        Long resolvedStudentId = studentId;
        if (resolvedStudentId == null || resolvedStudentId <= 0) {
            resolvedStudentId = studentRepository.findByUserId(actor.getId())
                    .map(student -> student.getId())
                    .orElse(null);
        }
        if (resolvedStudentId != null) {
            attendanceService.trackLeave(id, resolvedStudentId);
        }
        return service.getById(id);
    }

    // Generic read endpoints
    @GetMapping("/api/live-classes")
    public List<LiveClass> getAll(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size
    ) {
        return service.getAll(service.latestPage(page, size));
    }

    @GetMapping("/api/live-classes/{id}")
    public LiveClass getById(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @GetMapping("/api/live-classes/upcoming")
    public List<LiveClass> getUpcomingGeneric(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size
    ) {
        return service.getUpcoming(service.latestPage(page, size));
    }

    @GetMapping("/api/live-classes/ongoing")
    public List<LiveClass> getOngoingGeneric(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size
    ) {
        return service.getOngoing(service.latestPage(page, size));
    }

    @GetMapping("/api/live-classes/completed")
    public List<LiveClass> getCompletedGeneric(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size
    ) {
        return service.getCompleted(service.latestPage(page, size));
    }

    @GetMapping("/api/live-classes/{id}/details")
    public LiveClassDetailsResponse getSessionDetails(@PathVariable("id") Long id) {
        return service.getSessionDetails(id);
    }

    @GetMapping({"/api/teacher/live-classes/summaries", "/api/student/live-classes/summaries"})
    public List<LiveClassSummaryResponse> getSessionSummaries(
            @RequestParam(value = "status", required = false) LiveClassStatus status,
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

    @GetMapping({"/api/teacher/live-classes/lookups", "/api/student/live-classes/lookups"})
    public LiveClassLookupResponse getLookups(
            @RequestParam(value = "teacherIds", required = false) List<Long> teacherIds,
            @RequestParam(value = "courseIds", required = false) List<Long> courseIds,
            @RequestParam(value = "subjectIds", required = false) List<Long> subjectIds,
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

    // Recordings role split
    @PostMapping(value = "/api/teacher/live-classes/{id}/recordings", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LiveClassRecordingResponse teacherUploadRecording(@PathVariable("id") Long id,
                                                             @RequestPart("file") MultipartFile file,
                                                             @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds,
                                                             HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return recordingService.upload(id, file, durationSeconds);
    }

    @GetMapping("/api/student/live-classes/{id}/recordings")
    public List<LiveClassRecordingResponse> studentListRecordings(@PathVariable("id") Long id,
                                                                  HttpServletRequest request) {
        studentAuthGuard.requireStudent(request);
        return recordingService.listByClass(id);
    }

    @GetMapping("/api/student/live-classes/recordings/{recordingId}/stream")
    public ResponseEntity<byte[]> studentStreamRecording(@PathVariable("recordingId") Long recordingId,
                                                         HttpServletRequest request) {
        studentAuthGuard.requireStudent(request);
        LiveClassRecording recording = recordingService.getRecordingEntity(recordingId);
        String contentType = recording.getContentType() != null ? recording.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDisposition(ContentDisposition.inline().filename(recording.getFileName()).build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(recording.getData());
    }
}
