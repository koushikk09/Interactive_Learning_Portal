package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DifficultyDistributionDetailDTO {
    private DifficultyStatDTO easy;
    private DifficultyStatDTO medium;
    private DifficultyStatDTO hard;
}