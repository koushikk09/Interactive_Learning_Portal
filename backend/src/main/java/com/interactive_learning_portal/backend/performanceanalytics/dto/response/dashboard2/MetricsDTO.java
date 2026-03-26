package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;
 /*
 Author : Sanjay Patendla
 Description : The basic KPI's for the student_overall analytics report which is accessed by the student and parent.
  */
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

/**
 * Top KPI cards for Dashboard 2 — Overall Analytics.
 * Shows rank, avg score, accuracy and streak at a glance.
 * Rank and totalStudents are from the last attempted test only.
 * Accuracy = total_correct / total_attempted_qs (not avg of per-test accuracies).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MetricsDTO {
    private Integer rank;
    private Integer totalStudents;
    private BigDecimal avgScore;
    private BigDecimal totalMarks;
    private BigDecimal accuracy;
    private Integer streak;
}