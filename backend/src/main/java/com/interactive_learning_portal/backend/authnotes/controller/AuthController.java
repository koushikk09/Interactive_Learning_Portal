package com.interactive_learning_portal.backend.authnotes.controller;

import com.interactive_learning_portal.backend.authnotes.dto.AdminRegisterRequest;
import com.interactive_learning_portal.backend.authnotes.dto.TeacherRegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.interactive_learning_portal.backend.authnotes.dto.StudentRegisterRequest;
import com.interactive_learning_portal.backend.authnotes.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/student")
    public ResponseEntity<String> registerStudent(
            @RequestBody StudentRegisterRequest request) {

        authService.registerStudent(request);
        return ResponseEntity.ok("Student Registered Successfully");
    }
    @PostMapping("/register/teacher")
    public ResponseEntity<String> registerTeacher(
            @RequestBody TeacherRegisterRequest request) {

        authService.registerTeacher(request);
        return ResponseEntity.ok("Teacher Registered - Awaiting Admin Approval");
    }

    @PostMapping("/register/admin")
    public ResponseEntity<String> registerAdmin(
            @RequestBody AdminRegisterRequest request) {

        authService.registerAdmin(request);
        return ResponseEntity.ok("Admin Registered Successfully");
    }


}
