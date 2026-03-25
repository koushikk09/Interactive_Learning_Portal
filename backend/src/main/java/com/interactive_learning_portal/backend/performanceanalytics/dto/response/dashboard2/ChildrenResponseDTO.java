package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Parent's children list — called once when parent opens analytics.
 * Frontend builds child selector dropdown from this.
 * defaultStudentId = first child, selected automatically on load.
 * After selecting child, frontend calls enrollments API with that studentId.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChildrenResponseDTO {

    private List<Child> children;
    private Long defaultStudentId;

    /** One child entry in the dropdown */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Child {
        private Long studentId;
        private String studentName;
    }
}