package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DifficultyBreakdownDTO {
    // EASY, MEDIUM, HARD — comes from DB, never hardcoded
    private String difficulty;

    private Integer questions;
    private Integer correct;
    private Integer incorrect;
    private Integer unattempted;

    private BigDecimal accuracy;
}
