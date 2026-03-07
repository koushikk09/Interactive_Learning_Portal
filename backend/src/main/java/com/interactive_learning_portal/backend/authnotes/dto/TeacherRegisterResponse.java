package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.Getter;

public class TeacherRegisterResponse {
    @Getter
    private String status;
    private String message;

    public TeacherRegisterResponse(String status,String message){
        this.status=status;
        this.message=message;
    }
    public String getMessage(){
        return message;
    }
}
