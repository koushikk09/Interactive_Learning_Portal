package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDoubtListDTO {

    private Long id;

    private String title;

    private String subjectName;

    private String status;
    private Long totalDoubts;

    private Long openDoubts;

    private Long unreadCount;

    private LocalDateTime lastDoubtTimestamp;
}