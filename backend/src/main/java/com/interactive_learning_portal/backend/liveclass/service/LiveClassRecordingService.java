/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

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
// Feature: Liveclass module component
public class LiveClassRecordingService {

// Section: Fields and dependencies

    private final LiveClassRecordingRepository recordingRepository;
    private final LiveClassRepository liveClassRepository;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveClassRecordingRepository recordingRepository, LiveClassRepository liveClassRepository
 * Output: Instance of class
 */
    public LiveClassRecordingService(LiveClassRecordingRepository recordingRepository,
                                     LiveClassRepository liveClassRepository) {
        this.recordingRepository = recordingRepository;
        this.liveClassRepository = liveClassRepository;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId, MultipartFile file, Integer durationSeconds
 * Output: LiveClassRecordingResponse
 */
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
        liveClass.setRecordingUrl("/api/live-classes/recordings/" + saved.getId() + "/stream");
        if (durationSeconds != null && durationSeconds > 0) {
            liveClass.setRecordingDurationMinutes((int) Math.ceil(durationSeconds / 60.0));
        }
        liveClassRepository.save(liveClass);

        return toResponse(saved);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId
 * Output: List<LiveClassRecordingResponse>
 */
    public List<LiveClassRecordingResponse> listByClass(Long liveClassId) {
        return recordingRepository.findByLiveClass_IdOrderByCreatedAtDesc(liveClassId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long recordingId
 * Output: LiveClassRecording
 */
    public LiveClassRecording getRecordingEntity(Long recordingId) {
        return recordingRepository.findById(recordingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recording not found"));
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClassRecording recording
 * Output: LiveClassRecordingResponse
 */
    private LiveClassRecordingResponse toResponse(LiveClassRecording recording) {
        LiveClassRecordingResponse response = new LiveClassRecordingResponse();
        response.setId(recording.getId());
        response.setClassId(recording.getLiveClass().getId());
        response.setFileName(recording.getFileName());
        response.setContentType(recording.getContentType());
        response.setSizeBytes(recording.getSizeBytes());
        response.setDurationSeconds(recording.getDurationSeconds());
        response.setCreatedAt(recording.getCreatedAt());
        response.setDownloadUrl("/api/live-classes/recordings/" + recording.getId() + "/stream");
        return response;
    }
}

