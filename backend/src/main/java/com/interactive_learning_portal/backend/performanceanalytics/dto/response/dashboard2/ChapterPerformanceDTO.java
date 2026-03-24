package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChapterPerformanceDTO {
    private Long chapterId;
    private String chapterName;
    private Integer totalQuestions;
    private Integer correct;
    private Integer incorrect;
    private Integer skipped;
    private BigDecimal accuracy;
    private BigDecimal avgTimeSeconds;
    private List<TopicPerformanceDTO> topics;
}