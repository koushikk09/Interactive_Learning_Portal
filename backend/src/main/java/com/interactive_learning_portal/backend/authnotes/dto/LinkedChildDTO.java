package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LinkedChildDTO {

    private Long studentId;
    private String fullName;

}
