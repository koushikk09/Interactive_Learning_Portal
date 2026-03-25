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
 * Purpose: Gets id.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
    }

/**
 * Purpose: Sets id.
 * Inputs: Long id
 * Output: void
 */
    public void setId(Long id) {
        this.id = id;
    }

/**
 * Purpose: Gets class id.
 * Inputs: None
 * Output: Long
 */
    public Long getClassId() {
        return classId;
    }

/**
 * Purpose: Sets class id.
 * Inputs: Long classId
 * Output: void
 */
    public void setClassId(Long classId) {
        this.classId = classId;
    }

/**
 * Purpose: Gets file name.
 * Inputs: None
 * Output: String
 */
    public String getFileName() {
        return fileName;
    }

/**
 * Purpose: Sets file name.
 * Inputs: String fileName
 * Output: void
 */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

/**
 * Purpose: Gets content type.
 * Inputs: None
 * Output: String
 */
    public String getContentType() {
        return contentType;
    }

/**
 * Purpose: Sets content type.
 * Inputs: String contentType
 * Output: void
 */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

/**
 * Purpose: Gets size bytes.
 * Inputs: None
 * Output: Long
 */
    public Long getSizeBytes() {
        return sizeBytes;
    }

/**
 * Purpose: Sets size bytes.
 * Inputs: Long sizeBytes
 * Output: void
 */
    public void setSizeBytes(Long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

/**
 * Purpose: Gets duration seconds.
 * Inputs: None
 * Output: Integer
 */
    public Integer getDurationSeconds() {
        return durationSeconds;
    }

/**
 * Purpose: Sets duration seconds.
 * Inputs: Integer durationSeconds
 * Output: void
 */
    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

/**
 * Purpose: Gets created at.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

/**
 * Purpose: Sets created at.
 * Inputs: LocalDateTime createdAt
 * Output: void
 */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

/**
 * Purpose: Gets download url.
 * Inputs: None
 * Output: String
 */
    public String getDownloadUrl() {
        return downloadUrl;
    }

/**
 * Purpose: Sets download url.
 * Inputs: String downloadUrl
 * Output: void
 */
    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}

