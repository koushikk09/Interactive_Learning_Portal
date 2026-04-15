package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingDoubtResponse {

    private Long doubtId;
    private Long studentId;
    private String studentName;
    private String avatarInitials;
    private String avatarColor;

    private String questionText;
    private String subjectName;
    private String chapterName;

    private LocalDateTime askedAt;

    /** Human-readable "time ago" label e.g. "18m ago", "2h ago" */
    private String timeAgo;

    /** Whether this doubt is marked urgent */
    private boolean urgent;
}
