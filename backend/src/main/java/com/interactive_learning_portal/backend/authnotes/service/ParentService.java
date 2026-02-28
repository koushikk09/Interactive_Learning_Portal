package com.interactive_learning_portal.backend.authnotes.service;
import com.interactive_learning_portal.backend.authnotes.dto.ParentDTO;
import com.interactive_learning_portal.backend.authnotes.entity.Parent;
import com.interactive_learning_portal.backend.authnotes.repository.ParentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ParentService {

    private final ParentRepository parentRepository;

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