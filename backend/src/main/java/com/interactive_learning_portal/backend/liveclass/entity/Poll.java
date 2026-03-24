/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "polls")
// Feature: Liveclass module component
public class Poll {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "live_class_id", nullable = false)
    private LiveClass liveClass;

    @Column(nullable = false, length = 500)
    private String question;

    @Column(name = "options_json", columnDefinition = "TEXT")
    private String optionsJson;

    @Column(name = "option1", nullable = false, length = 255)
    private String option1;

    @Column(name = "option2", nullable = false, length = 255)
    private String option2;

    @Column(name = "option3", length = 255)
    private String option3;

    @Column(nullable = false)
    private Boolean active = true;

/**
 * Purpose: Performs module logic for liveclass feature.
 * Inputs: None
 * Output: LocalDateTime createdAt = LocalDateTime.
 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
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
    public String getQuestion() {
        return question;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String question
 * Output: void
 */
    public void setQuestion(String question) {
        this.question = question;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getOptionsJson() {
        return optionsJson;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String optionsJson
 * Output: void
 */
    public void setOptionsJson(String optionsJson) {
        this.optionsJson = optionsJson;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getOption1() {
        return option1;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String option1
 * Output: void
 */
    public void setOption1(String option1) {
        this.option1 = option1;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getOption2() {
        return option2;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String option2
 * Output: void
 */
    public void setOption2(String option2) {
        this.option2 = option2;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getOption3() {
        return option3;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String option3
 * Output: void
 */
    public void setOption3(String option3) {
        this.option3 = option3;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getActive() {
        return active;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Boolean active
 * Output: void
 */
    public void setActive(Boolean active) {
        this.active = active;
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

