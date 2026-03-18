package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KpisDTO {

    // From test_reports — last attempted test
    private Integer overallRank;
    private Integer totalStudents;

    // Avg score across all attempts for this student+exam
    private BigDecimal avgScore;
    private BigDecimal maxPossibleScore;

    // From student_stats — total_correct / total_attempted_qs
    private BigDecimal overallAccuracy;

    // From daily_activity
    private Integer currentStreak;
    private Integer maxStreak;
}