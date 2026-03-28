package com.interactive_learning_portal.backend.authnotes.service;
import com.interactive_learning_portal.backend.authnotes.dto.LinkedChildDTO;
import com.interactive_learning_portal.backend.authnotes.dto.ParentDTO;
import com.interactive_learning_portal.backend.authnotes.entity.Parent;
import com.interactive_learning_portal.backend.authnotes.repository.ParentRepository;
import com.interactive_learning_portal.backend.authnotes.repository.ParentStudentMappingRepository;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ParentService {

    private final ParentRepository parentRepository;
    private final StudentRepository studentRepository;
    private final ParentStudentMappingRepository parentStudentMappingRepository;
    // Get parent by parent ID
    public ParentDTO getParentById(Long id) {

        log.debug("Fetching parent by id: {}", id);

        Parent parent = parentRepository.findByIdWithUser(id)
                .orElseThrow(() ->
                        new RuntimeException("Parent not found with id: " + id));

        return convertToDTO(parent);
    }

    // Get parent by user ID
    public ParentDTO getParentByUserId(Long userId) {

        log.debug("Fetching parent by user id: {}", userId);

        Parent parent = parentRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Parent not found with user id: " + userId));

        return convertToDTO(parent);
    }

    public List<LinkedChildDTO> getLinkedChildren(Long userId) {

        //  Step 1: userId → parent
        Parent parent = parentRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Parent not found with user id: " + userId));

        // Step 2: parentId → studentIds
        List<Long> studentIds =
                parentStudentMappingRepository.findStudentIdsByParentId(parent.getId());

        // Step 3: convert to DTO
        return studentIds.stream()
                .map(studentId -> studentRepository.findById(studentId)
                        .map(student -> new LinkedChildDTO(
                                student.getId(),
                                student.getUser().getFullName()
                        ))
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }
    // ENTITY → DTO
    private ParentDTO convertToDTO(Parent parent) {

        return ParentDTO.builder()
                .id(parent.getId())
                .userId(parent.getUser().getId())
                .fullName(parent.getUser().getFullName())
                .email(parent.getUser().getEmail())
                .profileImageUrl(parent.getUser().getProfileImageUrl())
                .build();
    }
}