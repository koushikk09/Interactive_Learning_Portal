package com.interactive_learning_portal.backend.authnotes.controller;

import com.interactive_learning_portal.backend.authnotes.dto.*;
import com.interactive_learning_portal.backend.authnotes.service.AuthService;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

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
    public ResponseEntity<TeacherRegisterResponse> registerTeacher(
            @RequestBody TeacherRegisterRequest request) {

        authService.registerTeacher(request);
        return ResponseEntity.ok(new TeacherRegisterResponse("VERIFICATION_SENT","Verification email sent. Please check your email."));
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
    public void verifyEmail(
            @RequestParam String token,
            HttpServletResponse response) throws IOException {

        System.out.println("Verify hit new code");
        String role = authService.verifyEmail(token);

        if ("TEACHER".equals(role)) {
            response.sendRedirect("http://localhost:4200/verify-success?status=WAITING_ADMIN_APPROVAL");
            return;
        }

        if ("STUDENT".equals(role)) {
            response.sendRedirect("http://localhost:4200/verify-success?status=REGISTERED");
            return;
        }

        response.sendRedirect("http://localhost:4200/verify-success?status=ERROR");
    }
    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request){

        LoginResponse res=authService.login(request);

        if("ALREADY_LOGGED_IN".equals(res.getToken())){
            return ResponseEntity.status(409).body(res);
        }

        return ResponseEntity.ok(res);
    }

//    //Force-Login
//    @PostMapping("/force-login")
//    public ResponseEntity<?> forceLogin(@RequestBody LoginRequest request,
//                                        HttpServletResponse response) {
//
//        LoginResponse res = authService.forceLogin(request);
//        addTokenCookie(response, res.getToken());
//
//        return ResponseEntity.ok(res);
//    }
    // ================= FORGOT PASSWORD =================
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @RequestBody ForgotPasswordRequest request){

        return ResponseEntity.ok(
                authService.forgotPassword(request.getEmail())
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
//    private void addTokenCookie(HttpServletResponse response, String token){
//
//        ResponseCookie cookie = ResponseCookie.from("token", token)
//                .httpOnly(true)
//                .secure(false) // change true in production
//                .path("/")
//                .sameSite("Lax")
//                .build();
//
//        response.addHeader("Set-Cookie", cookie.toString());
//    }
}