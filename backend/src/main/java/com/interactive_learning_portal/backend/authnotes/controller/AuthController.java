package com.interactive_learning_portal.backend.authnotes.controller;

import com.interactive_learning_portal.backend.authnotes.dto.*;
import com.interactive_learning_portal.backend.authnotes.service.AuthService;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final AuthService authService;

    private final SubjectRepository subjectRepo;
    // STUDENT REGISTER
    @PostMapping("/register/student")
    public ResponseEntity<String> registerStudent(
            @RequestBody StudentRegisterRequest request) {

        authService.registerStudent(request);
        return ResponseEntity.ok(
                "Student registered. Verify email to activate account."
        );
    }

    // TEACHER REGISTER
    @PostMapping("/register/teacher")
    public ResponseEntity<TeacherRegisterResponse> registerTeacher(
            @RequestBody TeacherRegisterRequest request) {

        authService.registerTeacher(request);
        return ResponseEntity.ok(new TeacherRegisterResponse("VERIFICATION_SENT","Verification email sent. Please check your email."));
    }
    @GetMapping("/subjects")
    public List<Subject> getAllSubjects() {
        return subjectRepo.findAll();
    }

    // ADMIN REGISTER
    @PostMapping("/register/admin")
    public ResponseEntity<String> registerAdmin(
            @RequestBody AdminRegisterRequest request) {

        authService.registerAdmin(request);
        return ResponseEntity.ok("Admin Registered Successfully");
    }

    // EMAIL VERIFICATION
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
    //RESEND VERIFICATION MAIL
    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerification(@RequestParam String email) {
        return ResponseEntity.ok(authService.resendVerificationEmail(email));
    }
    
    // LOGIN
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
    // FORGOT PASSWORD
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @RequestBody ForgotPasswordRequest request){

        return ResponseEntity.ok(
                authService.forgotPassword(request.getEmail())
        );
    }

    // RESET PASSWORD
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

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(Authentication auth){

//        if(auth == null){
//            System.out.println("unauthoized");
//        }
        CustomUserDetails user =
                (CustomUserDetails) auth.getPrincipal();

        return ResponseEntity.ok(
                authService.getMyProfile(user.getId())
        );
    }
}