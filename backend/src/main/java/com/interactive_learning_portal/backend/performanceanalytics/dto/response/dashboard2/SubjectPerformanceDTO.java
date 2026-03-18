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
public class SubjectPerformanceDTO {
    private Long subjectId;
    private String subjectName;
    private Integer correct;
    private Integer incorrect;
    private Integer unattempted;
    private BigDecimal accuracy;
}