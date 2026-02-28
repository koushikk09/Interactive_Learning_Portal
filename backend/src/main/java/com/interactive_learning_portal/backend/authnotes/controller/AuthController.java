package com.interactive_learning_portal.backend.authnotes.controller;

import com.interactive_learning_portal.backend.authnotes.dto.*;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import com.interactive_learning_portal.backend.authnotes.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(
            @RequestBody VerifyOtpRequest request) {

        authService.verifyOtp(
                request.getEmail(),
                request.getOtp()
        );

        return ResponseEntity.ok("Email verified successfully");
    }
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId = userDetails.getId();

        return ResponseEntity.ok(
                authService.changePassword(userId, request)
        );
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email){
        return ResponseEntity.ok(authService.forgotPassword(email));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request){
        return ResponseEntity.ok(authService.resetPassword(request));
    }

}
