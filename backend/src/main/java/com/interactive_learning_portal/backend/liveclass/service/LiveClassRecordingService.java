package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.LiveClassRecordingResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClassRecording;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRecordingRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LiveClassRecordingService {

    private final LiveClassRecordingRepository recordingRepository;
    private final LiveClassRepository liveClassRepository;

    public LiveClassRecordingService(LiveClassRecordingRepository recordingRepository,
                                     LiveClassRepository liveClassRepository) {
        this.recordingRepository = recordingRepository;
        this.liveClassRepository = liveClassRepository;
    }

    public LiveClassRecordingResponse upload(Long liveClassId, MultipartFile file, Integer durationSeconds) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recording file is required");
        }

        LiveClass liveClass = liveClassRepository.findById(liveClassId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Live class not found"));

        LiveClassRecording recording = new LiveClassRecording();
        recording.setLiveClass(liveClass);
        recording.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "recording.webm");
        recording.setContentType(file.getContentType() != null ? file.getContentType() : "video/webm");
        recording.setSizeBytes(file.getSize());
        recording.setDurationSeconds(durationSeconds != null && durationSeconds > 0 ? durationSeconds : null);
        recording.setCreatedAt(LocalDateTime.now());

        try {
            recording.setData(file.getBytes());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read recording bytes", e);
        }

        LiveClassRecording saved = recordingRepository.save(recording);
        liveClass.setRecordingUrl("/api/teacher/live-classes/recordings/" + saved.getId() + "/stream");
        if (durationSeconds != null && durationSeconds > 0) {
            liveClass.setRecordingDurationMinutes((int) Math.ceil(durationSeconds / 60.0));
        }
        liveClassRepository.save(liveClass);

        return toResponse(saved);
    }

    public List<LiveClassRecordingResponse> listByClass(Long liveClassId) {
        return recordingRepository.findByLiveClass_IdOrderByCreatedAtDesc(liveClassId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public LiveClassRecording getRecordingEntity(Long recordingId) {
        return recordingRepository.findById(recordingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recording not found"));
    }

    private LiveClassRecordingResponse toResponse(LiveClassRecording recording) {
        LiveClassRecordingResponse response = new LiveClassRecordingResponse();
        response.setId(recording.getId());
        response.setClassId(recording.getLiveClass().getId());
        response.setFileName(recording.getFileName());
        response.setContentType(recording.getContentType());
        response.setSizeBytes(recording.getSizeBytes());
        response.setDurationSeconds(recording.getDurationSeconds());
        response.setCreatedAt(recording.getCreatedAt());
        response.setDownloadUrl("/api/teacher/live-classes/recordings/" + recording.getId() + "/stream");
        return response;
    }
}

