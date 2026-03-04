package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class TopicRequestDTO {

    private String title;
    private String description;
    private Integer displayOrder;
    private String workbookUrl;
    private String notesUrl;
    private Boolean isDemo;
    private Boolean isActive;
    private Long chapterId;   // Instead of sending full Chapter object

    // ===== Getters and Setters =====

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

    public Long getChapterId() { return chapterId; }
    public void setChapterId(Long chapterId) { this.chapterId = chapterId; }
}