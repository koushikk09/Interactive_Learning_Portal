package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.config.JwtUtil;
import com.interactive_learning_portal.backend.authnotes.dto.*;
import com.interactive_learning_portal.backend.authnotes.entity.*;
import com.interactive_learning_portal.backend.authnotes.enums.*;
import com.interactive_learning_portal.backend.authnotes.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    private final OtpService otpService;
    private final EmailService emailService;

    // =====================================================
    // STUDENT REGISTRATION
    // =====================================================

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

    // =====================================================
    // TEACHER REGISTRATION
    // =====================================================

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

    // =====================================================
    // ADMIN REGISTRATION
    // =====================================================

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

    // =====================================================
    // VERIFY OTP
    // =====================================================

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

    // =====================================================
    // LOGIN (JWT AUTHENTICATION)
    // =====================================================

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

        // Teacher approval check
        if (role.equals("TEACHER")) {
            Teacher teacher = teacherRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Teacher profile missing"));

            if (teacher.getVerificationStatus() != VerificationStatus.APPROVED)
                throw new RuntimeException("Teacher not approved by admin");
        }

        String token = jwtUtil.generateToken(user.getEmail(), role);

        String redirect;

        switch (role) {
            case "STUDENT":
                redirect = "/student/dashboard";
                break;
            case "TEACHER":
                redirect = "/teacher/dashboard";
                break;
            case "ADMIN":
                redirect = "/admin/dashboard";
                break;
            default:
                redirect = "/login";
        }

        return new LoginResponse(token, role, redirect);
    }
}