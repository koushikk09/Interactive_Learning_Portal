package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
@AllArgsConstructor
public class TeacherRegisterResponse {
    @Getter
    private String status;
    private String message;

}
