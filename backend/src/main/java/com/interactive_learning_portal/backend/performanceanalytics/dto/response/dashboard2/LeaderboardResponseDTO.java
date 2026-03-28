package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Leaderboard embedded in StudentOverallResponse.
 * Based on last attempted test by this student.
 * Top 5 entries shown + current user appended if not in top 5.
 * isCurrentUser = true only for requesting student.
 */
@Data @NoArgsConstructor @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeaderboardResponseDTO {

    private List<Entry> entries;

    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Entry {
        private Integer rank;
        private String name;
        private Boolean isCurrentUser;
    }
}