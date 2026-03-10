package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.LiveClassCountsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassDetailsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassRecordingResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassSummaryResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassRecordingService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassService;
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

    public RoleBasedLiveClassController(LiveClassService service,
                                        LiveClassRecordingService recordingService) {
        this.service = service;
        this.recordingService = recordingService;
    }

    // Teacher create/update/delete aliases
    @PostMapping("/api/teacher/live-classes/instant")
    public LiveClass teacherCreateInstant(@RequestBody LiveClass liveClass) {
        return service.createInstantMeeting(liveClass);
    }

    @PostMapping("/api/teacher/live-classes/schedule")
    public LiveClass teacherSchedule(@RequestBody LiveClass liveClass) {
        return service.scheduleMeeting(liveClass);
    }

    @PutMapping("/api/teacher/live-classes/{id}")
    public LiveClass teacherUpdate(@PathVariable Long id, @RequestBody LiveClass liveClass) {
        return service.updateMeeting(id, liveClass);
    }

    @DeleteMapping("/api/teacher/live-classes/{id}")
    public String teacherDelete(@PathVariable Long id) {
        service.deleteScheduledLiveClass(id);
        return "Live class deleted successfully";
    }

    // Student join alias
    @PostMapping("/api/student/live-classes/{id}/join")
    public LiveClass studentJoin(@PathVariable Long id) {
        return service.joinAsStudent(id);
    }

    // Role-based read aliases
    @GetMapping({"/api/teacher/live-classes", "/api/student/live-classes"})
    public List<LiveClass> getAll() {
        return service.getAll();
    }

    @GetMapping({"/api/teacher/live-classes/{id}", "/api/student/live-classes/{id}"})
    public LiveClass getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping({"/api/teacher/live-classes/upcoming", "/api/student/live-classes/upcoming"})
    public List<LiveClass> getUpcoming() {
        return service.getUpcoming();
    }

    @GetMapping({"/api/teacher/live-classes/ongoing", "/api/student/live-classes/ongoing"})
    public List<LiveClass> getOngoing() {
        return service.getOngoing();
    }

    @GetMapping({"/api/teacher/live-classes/completed", "/api/student/live-classes/completed"})
    public List<LiveClass> getCompleted() {
        return service.getCompleted();
    }

    @GetMapping({"/api/teacher/live-classes/{id}/counts", "/api/student/live-classes/{id}/counts"})
    public LiveClassCountsResponse getCounts(@PathVariable Long id) {
        return service.getCounts(id);
    }

    @GetMapping({"/api/teacher/live-classes/{id}/summary", "/api/student/live-classes/{id}/summary"})
    public LiveClassSummaryResponse getSessionSummary(@PathVariable Long id) {
        return service.getSessionSummary(id);
    }

    @GetMapping({"/api/teacher/live-classes/{id}/details", "/api/student/live-classes/{id}/details"})
    public LiveClassDetailsResponse getSessionDetails(@PathVariable Long id) {
        return service.getSessionDetails(id);
    }

    @GetMapping({"/api/teacher/live-classes/summaries", "/api/student/live-classes/summaries"})
    public List<LiveClassSummaryResponse> getSessionSummaries(
            @RequestParam(required = false) LiveClassStatus status
    ) {
        return service.getSessionSummaries(status);
    }

    @GetMapping({"/api/teacher/live-classes/lookups", "/api/student/live-classes/lookups"})
    public LiveClassLookupResponse getLookups(
            @RequestParam(required = false) List<Long> teacherIds,
            @RequestParam(required = false) List<Long> courseIds,
            @RequestParam(required = false) List<Long> subjectIds
    ) {
        return service.getLookupData(teacherIds, courseIds, subjectIds);
    }

    // Recordings role split
    @PostMapping(value = "/api/teacher/live-classes/{id}/recordings", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LiveClassRecordingResponse teacherUploadRecording(@PathVariable Long id,
                                                             @RequestPart("file") MultipartFile file,
                                                             @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds) {
        return recordingService.upload(id, file, durationSeconds);
    }

    @GetMapping("/api/student/live-classes/{id}/recordings")
    public List<LiveClassRecordingResponse> studentListRecordings(@PathVariable Long id) {
        return recordingService.listByClass(id);
    }

    @GetMapping("/api/student/live-classes/recordings/{recordingId}/stream")
    public ResponseEntity<byte[]> studentStreamRecording(@PathVariable Long recordingId) {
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
