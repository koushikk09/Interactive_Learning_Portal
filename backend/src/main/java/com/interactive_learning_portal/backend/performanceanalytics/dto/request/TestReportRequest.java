package com.interactive_learning_portal.backend.performanceanalytics.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestReportRequest {
    /*
     Optional subject filter — if null, return all subjects
     Passed as query param: ?subjectId=1 : Can access subject specific analytics of that particular test
    */
    private Long subjectId;
}
