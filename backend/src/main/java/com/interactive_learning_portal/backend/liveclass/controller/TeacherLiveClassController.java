package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.LiveClassRecordingResponse;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClassRecording;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.service.AttendanceService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassRecordingService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/teacher/live-classes")
@CrossOrigin
public class TeacherLiveClassController {

    private final LiveClassService service;
    private final LiveClassRecordingService recordingService;
    private final AttendanceService attendanceService;

    public TeacherLiveClassController(LiveClassService service,
                                      LiveClassRecordingService recordingService,
                                      AttendanceService attendanceService) {
        this.service = service;
        this.recordingService = recordingService;
        this.attendanceService = attendanceService;
    }

    @PostMapping("/instant")
    public LiveClass createInstant(@RequestBody LiveClass liveClass) {
        return service.createInstantMeeting(liveClass);
    }

    @PostMapping("/schedule")
    public LiveClass schedule(@RequestBody LiveClass liveClass) {
        return service.scheduleMeeting(liveClass);
    }

    @PutMapping("/{id}")
    public LiveClass update(@PathVariable("id") Long id, @RequestBody LiveClass liveClass) {
        return service.updateMeeting(id, liveClass);
    }

    @PostMapping("/{id}/join")
    public LiveClass join(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @PostMapping("/{id}/leave")
    public LiveClass leave(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}/start")
    public LiveClass start(@PathVariable("id") Long id) {
        return service.startMeeting(id);
    }

    @PutMapping("/{id}/end")
    public LiveClass end(@PathVariable("id") Long id) {
        return service.endMeeting(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable("id") Long id) {
        service.deleteScheduledLiveClass(id);
        return "Live class deleted successfully";
    }

    @PostMapping("/{id}/attendance/finalize")
    public AttendanceReportResponse finalizeAttendance(@PathVariable("id") Long id) {
        return attendanceService.finalizeAttendanceForClass(id);
    }

    @GetMapping("/{id}/attendance/{studentId}")
    public Attendance getStudentAttendance(@PathVariable("id") Long id, @PathVariable("studentId") Long studentId) {
        return attendanceService.getStudentAttendance(id, studentId);
    }

    @PostMapping(value = "/{id}/recordings", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LiveClassRecordingResponse uploadRecording(@PathVariable Long id,
                                                      @RequestPart("file") MultipartFile file,
                                                      @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds) {
        return recordingService.upload(id, file, durationSeconds);
    }

    @GetMapping("/{id}/recordings")
    public java.util.List<LiveClassRecordingResponse> listRecordings(@PathVariable("id") Long id) {
        return recordingService.listByClass(id);
    }

    @GetMapping("/recordings/{recordingId}/stream")
    public ResponseEntity<byte[]> streamRecording(@PathVariable("recordingId") Long recordingId) {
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

