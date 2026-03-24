/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "live_class_recordings")
// Feature: Liveclass module component
public class LiveClassRecording {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recording_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_id", nullable = false)
    private LiveClass liveClass;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] data;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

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
 * Output: LiveClass
 */
    public LiveClass getLiveClass() {
        return liveClass;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LiveClass liveClass
 * Output: void
 */
    public void setLiveClass(LiveClass liveClass) {
        this.liveClass = liveClass;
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
 * Output: byte[]
 */
    public byte[] getData() {
        return data;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: byte[] data
 * Output: void
 */
    public void setData(byte[] data) {
        this.data = data;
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
}

