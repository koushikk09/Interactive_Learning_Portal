/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Projection for lightweight recent attempt rows.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface StudentAttemptRecentView {
    Long getAttemptId();
    Long getTestId();
    String getTestName();
    Integer getTotalQuestions();
    Integer getTotalMarks();
    BigDecimal getScore();
    LocalDateTime getCompletedAt();
    String getChapterName();
    Integer getAttemptNumber();
}
