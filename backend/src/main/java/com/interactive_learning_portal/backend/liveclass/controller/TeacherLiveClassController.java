package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassRecordingResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassStatusResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClassRecording;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassRecordingService;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.List;

@RestController
@RequestMapping("/api/teacher/live-classes")
@CrossOrigin
public class TeacherLiveClassController {

    private final LiveClassService liveClassService;
    private final LiveClassRecordingService recordingService;

    public TeacherLiveClassController(LiveClassService liveClassService,
                                      LiveClassRecordingService recordingService) {
        this.liveClassService = liveClassService;
        this.recordingService = recordingService;
    }

    @GetMapping
    public List<LiveClass> list(@RequestParam(value = "teacherId", required = false) Long teacherId) {
        return teacherId != null ? liveClassService.getByTeacherId(teacherId) : liveClassService.getAll();
    }

    // ── Class lifecycle ────────────────────────────────────────────────────

    @PostMapping("/instant")
    public LiveClass createInstant(@RequestBody LiveClass liveClass) {
        return liveClassService.createInstantMeeting(liveClass);
    }

    @PostMapping("/schedule")
    public LiveClass schedule(@RequestBody LiveClass liveClass) {
        return liveClassService.scheduleMeeting(liveClass);
    }

    @PutMapping("/{id}")
    public LiveClass update(@PathVariable("id") Long id, @RequestBody LiveClass updates) {
        return liveClassService.updateMeeting(id, updates);
    }

    @PutMapping("/{id}/start")
    public LiveClass start(@PathVariable("id") Long id) {
        return liveClassService.startMeeting(id);
    }

    @PutMapping("/{id}/end")
    public LiveClass end(@PathVariable("id") Long id) {
        return liveClassService.endMeeting(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Long id) {
        liveClassService.deleteScheduledLiveClass(id);
        return ResponseEntity.ok("Deleted");
    }

    // ── Attendance ─────────────────────────────────────────────────────────

    @PostMapping("/{id}/join")
    public LiveClass teacherJoin(@PathVariable("id") Long id) {
        return liveClassService.getById(id);
    }

    @PostMapping("/{id}/leave")
    public LiveClass teacherLeave(@PathVariable("id") Long id) {
        return liveClassService.getById(id);
    }

    @GetMapping("/{id}/attendance-report")
    public AttendanceReportResponse attendanceReport(@PathVariable("id") Long id) {
        return liveClassService.getAttendanceReport(id);
    }

    // ── Recordings ─────────────────────────────────────────────────────────

    @PostMapping("/{liveClassId}/recordings")
    public LiveClassRecordingResponse uploadRecording(
            @PathVariable("liveClassId") Long liveClassId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "durationSeconds", required = false) Integer durationSeconds) {
        return recordingService.upload(liveClassId, file, durationSeconds);
    }

    @GetMapping("/{liveClassId}/recordings")
    public List<LiveClassRecordingResponse> listRecordings(@PathVariable("liveClassId") Long liveClassId) {
        return recordingService.listByClass(liveClassId);
    }

    /**
     * FIX: Stream recording with HTTP Range support so browsers can seek.
     * The old implementation loaded the full byte[] into ResponseEntity<byte[]>
     * which caused OOM errors for large files and prevented video seeking.
     *
     * Now uses StreamingResponseBody with Range header parsing so the browser
     * can request byte ranges (as all <video> elements do for seek operations).
     */
    @GetMapping("/recordings/{recordingId}/stream")
    public ResponseEntity<StreamingResponseBody> streamRecording(
            @PathVariable("recordingId") Long recordingId,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {

        LiveClassRecording recording = recordingService.getRecordingEntity(recordingId);
        byte[] data = recording.getData();
        long fileSize = (data != null) ? data.length : 0L;
        if (fileSize == 0L) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        String rawContentType = (recording.getContentType() != null && !recording.getContentType().isBlank())
                ? recording.getContentType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        String contentType = rawContentType.startsWith("video/")
                ? rawContentType
                : "video/webm";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename(recording.getFileName() != null ? recording.getFileName() : "recording.webm")
                        .build()
        );
        headers.set("Accept-Ranges", "bytes");
        // Allow the browser to use cached responses across navigations
        headers.set("Cache-Control", "no-cache");

        // ── Range request handling (required for video seeking) ────────────
        if (rangeHeader != null && rangeHeader.startsWith("bytes=") && data != null && fileSize > 0) {
            try {
                String rangeValue = rangeHeader.substring(6); // strip "bytes="
                String[] parts = rangeValue.split("-");
                long start = Long.parseLong(parts[0].trim());
                long end = (parts.length > 1 && !parts[1].trim().isEmpty())
                        ? Long.parseLong(parts[1].trim())
                        : fileSize - 1;

                // Clamp end to file size
                end = Math.min(end, fileSize - 1);

                if (start < 0 || start > end || start >= fileSize) {
                    // Unsatisfiable range
                    headers.set("Content-Range", "bytes */" + fileSize);
                    return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                            .headers(headers)
                            .build();
                }

                final long rangeStart = start;
                final long rangeLength = end - start + 1;

                headers.set("Content-Range", "bytes " + start + "-" + end + "/" + fileSize);
                headers.setContentLength(rangeLength);

                StreamingResponseBody body = outputStream ->
                        outputStream.write(data, (int) rangeStart, (int) rangeLength);

                return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                        .headers(headers)
                        .body(body);

            } catch (NumberFormatException e) {
                // Malformed range — fall through to full response
            }
        }

        // ── Full content response ──────────────────────────────────────────
        headers.setContentLength(fileSize);
        StreamingResponseBody body = outputStream -> {
            if (data != null) {
                outputStream.write(data);
            }
        };

        return ResponseEntity.ok()
                .headers(headers)
                .body(body);
    }
}
