package com.interactive_learning_portal.backend.authnotes.controller;

import com.interactive_learning_portal.backend.authnotes.dto.*;
import com.interactive_learning_portal.backend.authnotes.service.AuthService;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final AuthService authService;

    // ================= STUDENT REGISTER =================
    @PostMapping("/register/student")
    public ResponseEntity<String> registerStudent(
            @RequestBody StudentRegisterRequest request) {

        authService.registerStudent(request);
        return ResponseEntity.ok(
                "Student registered. Verify email to activate account."
        );
    }

    // ================= TEACHER REGISTER =================
    @PostMapping("/register/teacher")
    public ResponseEntity<String> registerTeacher(
            @RequestBody TeacherRegisterRequest request) {

        authService.registerTeacher(request);
        return ResponseEntity.ok(
                "Teacher registered. Verify email and wait for admin approval."
        );
    }

    // ================= ADMIN REGISTER =================
    @PostMapping("/register/admin")
    public ResponseEntity<String> registerAdmin(
            @RequestBody AdminRegisterRequest request) {

        authService.registerAdmin(request);
        return ResponseEntity.ok("Admin Registered Successfully");
    }

    // ================= EMAIL VERIFICATION =================
    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(
            @RequestParam String token) {

        return ResponseEntity.ok(
                authService.verifyEmail(token)
        );
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request){

        return ResponseEntity.ok(authService.login(request));
    }

    // ================= CHANGE PASSWORD =================
    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId = userDetails.getId();

        return ResponseEntity.ok(
                authService.changePassword(userId, request)
        );
    }

    // ================= FORGOT PASSWORD =================
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @RequestParam String email){

        return ResponseEntity.ok(
                authService.forgotPassword(email)
        );
    }

    // ================= RESET PASSWORD =================
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @RequestBody ResetPasswordRequest request){

        return ResponseEntity.ok(
                authService.resetPassword(request)
        );
    }
}