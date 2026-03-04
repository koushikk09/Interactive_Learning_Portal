package com.interactive_learning_portal.backend.coursemanagement.dto;


import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class TopicResponseDTO {

    private Long id;
    private String title;
    private String description;
    private Integer displayOrder;
    private String workbookUrl;
    private String notesUrl;
    private Boolean isDemo;
    private Boolean isActive;
    private LocalDateTime createdAt;

    private Long chapterId;
    private String chapterTitle;

    private Integer videoCount;   // Instead of full video list

    // ===== Getters and Setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public String getWorkbookUrl() { return workbookUrl; }
    public void setWorkbookUrl(String workbookUrl) { this.workbookUrl = workbookUrl; }

    public String getNotesUrl() { return notesUrl; }
    public void setNotesUrl(String notesUrl) { this.notesUrl = notesUrl; }

    public Boolean getIsDemo() { return isDemo; }
    public void setIsDemo(Boolean demo) { isDemo = demo; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Long getChapterId() { return chapterId; }
    public void setChapterId(Long chapterId) { this.chapterId = chapterId; }

    public String getChapterTitle() { return chapterTitle; }
    public void setChapterTitle(String chapterTitle) { this.chapterTitle = chapterTitle; }

    public Integer getVideoCount() { return videoCount; }
    public void setVideoCount(Integer videoCount) { this.videoCount = videoCount; }
}