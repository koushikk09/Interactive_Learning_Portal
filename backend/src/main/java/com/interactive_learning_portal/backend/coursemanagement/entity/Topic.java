package com.interactive_learning_portal.backend.coursemanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "TOPICS")
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Integer displayOrder;

    private String workbookUrl;
    private String notesUrl;

    private Boolean isDemo = false;
    private Boolean isActive = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ===== RELATIONSHIPS =====

    @ManyToOne
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Videos> videos;

    // ===== Getters and Setters =====

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Integer getDisplayOrder() { return displayOrder; }
    public String getWorkbookUrl() { return workbookUrl; }
    public String getNotesUrl() { return notesUrl; }
    public Boolean getIsDemo() { return isDemo; }
    public Boolean getIsActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Chapter getChapter() { return chapter; }
    public List<Videos> getVideos() { return videos; }

    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public void setWorkbookUrl(String workbookUrl) { this.workbookUrl = workbookUrl; }
    public void setNotesUrl(String notesUrl) { this.notesUrl = notesUrl; }
    public void setIsDemo(Boolean demo) { isDemo = demo; }
    public void setIsActive(Boolean active) { isActive = active; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setChapter(Chapter chapter) { this.chapter = chapter; }
    public void setVideos(List<Videos> videos) { this.videos = videos; }
}