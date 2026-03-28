package com.interactive_learning_portal.backend.performanceanalytics.service;
import com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2.ChildrenResponseDTO;
import com.interactive_learning_portal.backend.performanceanalytics.repository.AnalyticsQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParentAnalyticsService {
    private final AnalyticsQueryRepository analyticsQueryRepository;

    @Transactional(readOnly = true)
    public ChildrenResponseDTO getChildren(Long parentId) {
        List<Object[]> rows = analyticsQueryRepository.getChildrenForParent(parentId);

        List<ChildrenResponseDTO.Child> children = new ArrayList<>();
        for (Object[] row : rows) {
            Long studentId = ((Number) row[0]).longValue();
            String studentName = (String) row[1];
            children.add(new ChildrenResponseDTO.Child(studentId, studentName));
        }

        Long defaultStudentId = children.isEmpty() ? null : children.get(0).getStudentId();
        return new ChildrenResponseDTO(children, defaultStudentId);
    }

    @Transactional(readOnly = true)
    public boolean isParentOfStudent(Long parentId, Long studentId) {
        return analyticsQueryRepository.isParentOfStudent(parentId, studentId);
    }

}
