package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Student enrollment list — called once when dashboard loads.
 * Frontend uses this to build the course/exam selector dropdown.
 * defaultCourseId = first active enrollment, frontend selects it automatically.
 * type = "FULL_COURSE" → show all subjects.
 * type = "SUBJECT_COURSE" → show only enrolled subject (subjectId not null).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EnrollmentsResponseDTO {

    private Long studentId;
    private String studentName;
    private List<Enrollment> enrollments;
    private Long defaultCourseId;

    /** One enrollment entry in the course selector */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Enrollment {
        private Long courseId;
        private String courseName;
        private Long examId;
        private String examName;
        private Long subjectId;      // null if FULL_COURSE
        private String subjectName;  // null if FULL_COURSE
        private String type;         // "FULL_COURSE" or "SUBJECT_COURSE"
    }
}