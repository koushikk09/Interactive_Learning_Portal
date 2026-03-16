package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChapterBreakdownDTO {
    private Long chapterId;
    private String chapterName;
    private String subjectName;

    private BigDecimal accuracy;
    private Integer correct;
    private Integer totalQuestions;

    // Used internally for weakness/strength score calculation
    // @JsonIgnore = not sent to frontend
    @JsonIgnore
    private Integer attempted;

    @JsonIgnore
    private Integer unattempted;
}
