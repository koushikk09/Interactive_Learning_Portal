/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto;

import java.time.LocalDateTime;

// Feature: Liveclass module component
public class LiveClassRecordingResponse {

// Section: Fields and dependencies
    private Long id;
    private Long classId;
    private String fileName;
    private String contentType;
    private Long sizeBytes;
    private Integer durationSeconds;
    private LocalDateTime createdAt;
    private String downloadUrl;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long id
 * Output: void
 */
    public void setId(Long id) {
        this.id = id;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getClassId() {
        return classId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long classId
 * Output: void
 */
    public void setClassId(Long classId) {
        this.classId = classId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getFileName() {
        return fileName;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String fileName
 * Output: void
 */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getContentType() {
        return contentType;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String contentType
 * Output: void
 */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getSizeBytes() {
        return sizeBytes;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long sizeBytes
 * Output: void
 */
    public void setSizeBytes(Long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getDurationSeconds() {
        return durationSeconds;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer durationSeconds
 * Output: void
 */
    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LocalDateTime createdAt
 * Output: void
 */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getDownloadUrl() {
        return downloadUrl;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String downloadUrl
 * Output: void
 */
    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}

