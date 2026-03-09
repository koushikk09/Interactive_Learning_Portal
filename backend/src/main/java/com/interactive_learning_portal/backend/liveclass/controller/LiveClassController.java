package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassCountsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassDetailsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassSummaryResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassRecordingResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClassRecording;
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
@RequestMapping("/api/live-classes")
@CrossOrigin
public class LiveClassController {

    private final LiveClassService service;
    private final LiveClassRecordingService recordingService;

    public LiveClassController(LiveClassService service,
                               LiveClassRecordingService recordingService) {
        this.service = service;
        this.recordingService = recordingService;
    }

    @PostMapping({"/instant", "/teacher/instant"})
    public LiveClass createInstant(@RequestBody LiveClass liveClass) {
        return service.createInstantMeeting(liveClass);
    }

    @PostMapping({"/schedule", "/teacher/schedule"})
    public LiveClass schedule(@RequestBody LiveClass liveClass) {
        return service.scheduleMeeting(liveClass);
    }

    @PostMapping("/student/{id}/join")
    public LiveClass joinAsStudent(@PathVariable Long id) {
        return service.joinAsStudent(id);
    }

    @PutMapping("/{id}/start")
    public LiveClass start(@PathVariable Long id) {
        return service.startMeeting(id);
    }

    @PutMapping("/{id}/end")
    public LiveClass end(@PathVariable Long id) {
        return service.endMeeting(id);
    }

    @PutMapping({"/{id}", "/teacher/{id}"})
    public LiveClass update(@PathVariable Long id, @RequestBody LiveClass liveClass) {
        return service.updateMeeting(id, liveClass);
    }

    @DeleteMapping({"/{id}", "/teacher/{id}"})
    public String delete(@PathVariable Long id) {
        service.deleteScheduledLiveClass(id);
        return "Live class deleted successfully";
    }

    @GetMapping
    public List<LiveClass> getAll() {
        return service.getAll();
    }

    @GetMapping("/lookups")
    public LiveClassLookupResponse getLookups(
            @RequestParam(required = false) List<Long> teacherIds,
            @RequestParam(required = false) List<Long> courseIds,
            @RequestParam(required = false) List<Long> subjectIds
    ) {
        return service.getLookupData(teacherIds, courseIds, subjectIds);
    }

    @GetMapping("/{id}")
    public LiveClass getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/upcoming")
    public List<LiveClass> getUpcoming() {
        return service.getUpcoming();
    }

    @GetMapping("/ongoing")
    public List<LiveClass> getOngoing() {
        return service.getOngoing();
    }

    @GetMapping("/completed")
    public List<LiveClass> getCompleted() {
        return service.getCompleted();
    }

    @GetMapping("/{id}/counts")
    public LiveClassCountsResponse getCounts(@PathVariable Long id) {
        return service.getCounts(id);
    }

    @GetMapping("/{id}/summary")
    public LiveClassSummaryResponse getSessionSummary(@PathVariable Long id) {
        return service.getSessionSummary(id);
    }

    @GetMapping("/{id}/details")
    public LiveClassDetailsResponse getSessionDetails(@PathVariable Long id) {
        return service.getSessionDetails(id);
    }

    @GetMapping("/summaries")
    public List<LiveClassSummaryResponse> getSessionSummaries(
            @RequestParam(required = false) LiveClassStatus status
    ) {
        return service.getSessionSummaries(status);
    }

    @GetMapping("/{id}/attendance-report")
    public AttendanceReportResponse getAttendanceReport(@PathVariable Long id) {
        return service.getAttendanceReport(id);
    }

    @GetMapping("/course/{courseId}/attendance-report")
    public AttendanceReportResponse getCourseAttendanceReport(@PathVariable Long courseId) {
        return service.getAttendanceReportByCourse(courseId);
    }

    @PostMapping(value = "/{id}/recordings", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LiveClassRecordingResponse uploadRecording(@PathVariable Long id,
                                                      @RequestPart("file") MultipartFile file,
                                                      @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds) {
        return recordingService.upload(id, file, durationSeconds);
    }

    @GetMapping("/{id}/recordings")
    public List<LiveClassRecordingResponse> listRecordings(@PathVariable Long id) {
        return recordingService.listByClass(id);
    }

    @GetMapping("/recordings/{recordingId}/stream")
    public ResponseEntity<byte[]> streamRecording(@PathVariable Long recordingId) {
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

