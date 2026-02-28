package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.config.JwtUtil;
import com.interactive_learning_portal.backend.authnotes.dto.*;
import com.interactive_learning_portal.backend.authnotes.entity.*;
import com.interactive_learning_portal.backend.authnotes.enums.*;
import com.interactive_learning_portal.backend.authnotes.repository.*;
import com.interactive_learning_portal.backend.authnotes.service.EmailService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final StudentRepository studentRepo;
    private final ParentRepository parentRepo;
    private final TeacherRepository teacherRepository;
    private final AdminRepository adminRepository;
    private final OtpRepository otpRepo;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    private final OtpService otpService;
    private final EmailService emailService;

    // STUDENT REGISTRATION
    @Transactional
    public void registerStudent(StudentRegisterRequest req) {

        if (userRepo.existsByEmail(req.email))
            throw new RuntimeException("Student already exists");

        User studentUser = new User();
        studentUser.setEmail(req.email);
        studentUser.setFullName(req.fullName);
        studentUser.setPasswordHash(encoder.encode(req.password));
        studentUser.setStatus(UserStatus.PENDING);
        studentUser.setEmailVerified(false);

        Role role = roleRepo.findByName("STUDENT");
        studentUser.getRoles().add(role);

        userRepo.save(studentUser);

        // OTP generation
        String otp = otpService.generateOtp(
                studentUser,
                OtpPurpose.EMAIL_VERIFICATION
        );

        emailService.sendOtp(studentUser.getEmail(), otp);

        Student student = new Student();
        student.setUser(studentUser);
        student.setParentName(req.parentName);
        student.setParentEmail(req.parentEmail);
        student.setDateOfBirth(req.dateOfBirth);
        student.setGradeLevel(req.gradeLevel);

        studentRepo.save(student);

        // create parent if not exists
        if (!userRepo.existsByEmail(req.parentEmail)) {

            User parentUser = new User();
            parentUser.setEmail(req.parentEmail);
            parentUser.setFullName(req.parentName);
            parentUser.setPasswordHash(encoder.encode("Temp@123"));
            parentUser.setStatus(UserStatus.PENDING);

            Role parentRole = roleRepo.findByName("PARENT");
            parentUser.getRoles().add(parentRole);

            userRepo.save(parentUser);

            Parent parent = new Parent();
            parent.setUser(parentUser);
            parentRepo.save(parent);
        }
    }

    // TEACHER REGISTRATION
    @Transactional
    public void registerTeacher(TeacherRegisterRequest req) {

        if (userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Teacher already exists");

        User teacherUser = new User();
        teacherUser.setEmail(req.getEmail());
        teacherUser.setFullName(req.getFullName());
        teacherUser.setPasswordHash(encoder.encode(req.getPassword()));
        teacherUser.setStatus(UserStatus.PENDING);
        teacherUser.setEmailVerified(false);

        Role role = roleRepo.findByName("TEACHER");
        teacherUser.getRoles().add(role);

        userRepo.save(teacherUser);

        String otp = otpService.generateOtp(
                teacherUser,
                OtpPurpose.EMAIL_VERIFICATION
        );

        emailService.sendOtp(teacherUser.getEmail(), otp);

        Teacher teacher = new Teacher();
        teacher.setUser(teacherUser);
        teacher.setVerificationStatus(VerificationStatus.PENDING);
        teacher.setQualification(req.getQualification());
        teacher.setSpecialization(req.getSpecialization());
        teacher.setExperienceYears(req.getExperienceYears());
        teacher.setBio(req.getBio());

        teacherRepository.save(teacher);
    }

    // ADMIN REGISTRATION
    @Transactional
    public void registerAdmin(AdminRegisterRequest req) {

        if (userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Admin already exists");

        User adminUser = new User();
        adminUser.setEmail(req.getEmail());
        adminUser.setFullName(req.getFullName());
        adminUser.setPasswordHash(encoder.encode(req.getPassword()));
        adminUser.setStatus(UserStatus.ACTIVE);
        adminUser.setEmailVerified(true);

        Role role = roleRepo.findByName("ADMIN");
        adminUser.getRoles().add(role);

        userRepo.save(adminUser);

        Admin admin = new Admin();
        admin.setUser(adminUser);

        adminRepository.save(admin);
    }

    // VERIFY OTP
    @Transactional
    public void verifyOtp(String email, String otpCode) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        OtpVerification otp = otpRepo
                .findTopByUserAndOtpCodeAndPurposeOrderByCreatedAtDesc(
                        user,
                        otpCode,
                        OtpPurpose.EMAIL_VERIFICATION
                )
                .orElseThrow(() -> new RuntimeException("Invalid OTP"));

        if (otp.getVerified())
            throw new RuntimeException("OTP already used");

        if (otp.getExpiresAt().isBefore(java.time.LocalDateTime.now()))
            throw new RuntimeException("OTP expired");

        otp.setVerified(true);
        otp.setOtpCode(null);

        user.setEmailVerified(true);
        user.setStatus(UserStatus.ACTIVE);

        userRepo.save(user);
        otpRepo.save(otp);
    }

    // LOGIN (JWT AUTHENTICATION)
    public LoginResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getEmailVerified())
            throw new RuntimeException("Please verify email first");

        if (user.getStatus() != UserStatus.ACTIVE)
            throw new RuntimeException("Account not active");

        String role = user.getRoles()
                .iterator()
                .next()
                .getName();

        if (role.equals("TEACHER")) {
            Teacher teacher = teacherRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Teacher profile missing"));

            if (teacher.getVerificationStatus() != VerificationStatus.APPROVED)
                throw new RuntimeException("Teacher not approved by admin");
        }

        String token = jwtUtil.generateToken(user.getEmail(), role);

        String redirect = switch (role) {
            case "STUDENT" -> "/student/dashboard";
            case "TEACHER" -> "/teacher/dashboard";
            case "ADMIN" -> "/admin/dashboard";
            default -> "/login";
        };

        return new LoginResponse(token, role, redirect);
    }


    // CHANGE PASSWORD
    public String changePassword(Long userId,
                                 ChangePasswordRequest request) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(
                request.getOldPassword(),
                user.getPasswordHash())) {

            throw new RuntimeException("Old password incorrect");
        }

        if (!request.getNewPassword()
                .equals(request.getConfirmPassword())) {

            throw new RuntimeException("Passwords do not match");
        }

        user.setPasswordHash(
                encoder.encode(request.getNewPassword())
        );

        userRepo.save(user);

        return "Password changed successfully";
    }

    // TEACHER APPROVAL EMAIL
    private void sendTeacherApprovalRequestToAdmin(Teacher teacher) {

        List<Admin> admins = adminRepository.findAll();

        for (Admin admin : admins) {

            String approveLink =
                    "http://localhost:8080/admin/teacher/action?teacherId="
                            + teacher.getId() + "&action=APPROVE";

            String rejectLink =
                    "http://localhost:8080/admin/teacher/action?teacherId="
                            + teacher.getId() + "&action=REJECT";

            String message =
                    "New Teacher Registration Request\n\n" +
                            "Name: " + teacher.getUser().getFullName() + "\n" +
                            "Email: " + teacher.getUser().getEmail() + "\n\n" +
                            "Approve:\n" + approveLink + "\n\n" +
                            "Reject:\n" + rejectLink;

            emailService.sendEmail(
                    admin.getUser().getEmail(),
                    "Teacher Approval Required",
                    message
            );
        }
    }
    // CREATE PARENT ACCOUNT
    private void createParentAccountIfNotExists(Student student) {

        String parentEmail = student.getParentEmail();
        String parentName = student.getParentName();

        String rawPassword =
                String.format("%08d", new Random().nextInt(100000000));

        User parentUser;

        if (userRepo.existsByEmail(parentEmail)) {

            parentUser = userRepo.findByEmail(parentEmail)
                    .orElseThrow(() -> new RuntimeException("Parent not found"));

        } else {

            parentUser = new User();
            parentUser.setEmail(parentEmail);
            parentUser.setFullName(parentName);
            parentUser.setPasswordHash(encoder.encode(rawPassword));
            parentUser.setEmailVerified(true);
            parentUser.setStatus(UserStatus.ACTIVE);

            Role role = roleRepo.findByName("PARENT");
            parentUser.getRoles().add(role);

            userRepo.save(parentUser);

            Parent parent = new Parent();
            parent.setUser(parentUser);
            parentRepo.save(parent);
        }

        parentUser.setPasswordHash(encoder.encode(rawPassword));
        userRepo.save(parentUser);

        emailService.sendEmail(
                parentEmail,
                "Parent Account Credentials",
                "Parent account ready.\n\n"
                        + "Email: " + parentEmail
                        + "\nPassword: " + rawPassword
        );
    }

    @Transactional
    public String forgotPassword(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken =
                PasswordResetToken.builder()
                        .email(email)
                        .token(token)
                        .expiryDate(LocalDateTime.now().plusMinutes(15))
                        .build();

        tokenRepository.save(resetToken);

        String resetLink =
                "http://localhost:3000/reset-password?token=" + token;

        // send email
        emailService.sendEmail(
                user.getEmail(),
                "Reset Password",
                "Click below link to reset password:\n\n" + resetLink
        );
        System.out.println("RESET LINK: " + resetLink);

        return "Reset link sent to email";
    }
    @Transactional
    public String resetPassword(ResetPasswordRequest request) {

        PasswordResetToken resetToken =
                tokenRepository.findByToken(request.getToken())
                        .orElseThrow(() ->
                                new RuntimeException("Invalid reset token"));

        if (resetToken.isUsed())
            throw new RuntimeException("Token already used");

        if (resetToken.getExpiryDate()
                .isBefore(LocalDateTime.now()))
            throw new RuntimeException("Token expired");

        if (!request.getNewPassword()
                .equals(request.getConfirmPassword()))
            throw new RuntimeException("Passwords do not match");

        User user = userRepo.findByEmail(resetToken.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPasswordHash(
                encoder.encode(request.getNewPassword())
        );

        resetToken.setUsed(true);

        userRepo.save(user);
        tokenRepository.save(resetToken);

        return "Password reset successful";
    }
}