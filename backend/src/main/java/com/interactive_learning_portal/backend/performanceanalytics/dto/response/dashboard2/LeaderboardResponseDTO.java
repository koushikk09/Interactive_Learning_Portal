package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Leaderboard for Dashboard 2 — separate API called independently.
 * Shows top 10 students for the last test attempted by this student.
 * Current user always appears — in top 10 if ranked there, appended at end if not.
 * isCurrentUser = true only for the requesting student's entry.
 * name = "You" for current user entry.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeaderboardResponseDTO {

    private Long testId;
    private String testName;
    private List<Entry> entries;

    /** One entry in the leaderboard */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Entry {
        private Integer rank;
        private String name;
        private Boolean isCurrentUser;
    }
}