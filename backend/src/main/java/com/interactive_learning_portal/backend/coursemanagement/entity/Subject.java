package com.interactive_learning_portal.backend.coursemanagement.entity;

<<<<<<< HEAD
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
=======
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
>>>>>>> ed0f497c25fdfc0a45cbef6c517a5139eb8de680

@Entity
@Table(name = "SUBJECTS")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String iconUrl;
<<<<<<< HEAD
    private Integer displayOrder;
=======

    private Integer displayOrder;

>>>>>>> ed0f497c25fdfc0a45cbef6c517a5139eb8de680
    private Boolean isActive = true;
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

<<<<<<< HEAD
    // ✅ @JsonBackReference prevents infinite loop when serializing
    @JsonBackReference
=======
    // ===== RELATIONSHIPS =====

>>>>>>> ed0f497c25fdfc0a45cbef6c517a5139eb8de680
    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

<<<<<<< HEAD
    // ✅ REMOVED: chapters relationship was causing startup failure
    // because Chapter entity has no field named 'subject'
    // Since frontend only needs id, name, description — this is not needed

    // ===== Getters and Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
=======
    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Chapter> chapters;

    // ===== Getters and Setters =====
>>>>>>> ed0f497c25fdfc0a45cbef6c517a5139eb8de680

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

<<<<<<< HEAD
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
=======
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }
>>>>>>> ed0f497c25fdfc0a45cbef6c517a5139eb8de680

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

<<<<<<< HEAD
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
=======
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Course getCourse() {
        return course;
    }

    public List<Chapter> getChapters() {
        return chapters;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public void setChapters(List<Chapter> chapters) {
        this.chapters = chapters;
    }
>>>>>>> ed0f497c25fdfc0a45cbef6c517a5139eb8de680
}