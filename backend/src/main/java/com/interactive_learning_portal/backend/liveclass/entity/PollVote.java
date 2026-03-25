/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.interactive_learning_portal.backend.authnotes.entity.Student;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "poll_votes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"poll_id", "student_id"})
})
// Feature: Liveclass module component
public class PollVote {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "poll_id", nullable = false)
    private Poll poll;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "selected_option", nullable = false, length = 255)
    private String selectedOption;

/**
 * Purpose: Handles task.
 * Inputs: None
 * Output: LocalDateTime votedAt = LocalDateTime.
 */
    @Column(name = "voted_at", nullable = false)
    private LocalDateTime votedAt = LocalDateTime.now();

/**
 * Purpose: Gets id.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
    }

/**
 * Purpose: Gets poll.
 * Inputs: None
 * Output: Poll
 */
    public Poll getPoll() {
        return poll;
    }

/**
 * Purpose: Sets poll.
 * Inputs: Poll poll
 * Output: void
 */
    public void setPoll(Poll poll) {
        this.poll = poll;
    }

/**
 * Purpose: Gets student.
 * Inputs: None
 * Output: Student
 */
    public Student getStudent() {
        return student;
    }

/**
 * Purpose: Sets student.
 * Inputs: Student student
 * Output: void
 */
    public void setStudent(Student student) {
        this.student = student;
    }

/**
 * Purpose: Gets student id.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() {
        return student != null ? student.getId() : null;
    }

/**
 * Purpose: Sets student id.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) {
        if (studentId == null) {
            this.student = null;
            return;
        }
        if (this.student == null) {
            this.student = new Student();
        }
        this.student.setId(studentId);
    }

/**
 * Purpose: Gets selected option.
 * Inputs: None
 * Output: String
 */
    public String getSelectedOption() {
        return selectedOption;
    }

/**
 * Purpose: Sets selected option.
 * Inputs: String selectedOption
 * Output: void
 */
    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

/**
 * Purpose: Gets voted at.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getVotedAt() {
        return votedAt;
    }

/**
 * Purpose: Sets voted at.
 * Inputs: LocalDateTime votedAt
 * Output: void
 */
    public void setVotedAt(LocalDateTime votedAt) {
        this.votedAt = votedAt;
    }
}

