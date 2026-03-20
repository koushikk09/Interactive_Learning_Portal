package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeaderboardDTO {
    private Long testId;
    private String testName;
    private List<LeaderboardStudentDTO> topStudents;
    private LeaderboardStudentDTO currentUser;
}