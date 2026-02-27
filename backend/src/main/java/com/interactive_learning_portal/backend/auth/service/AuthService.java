package com.interactive_learning_portal.backend.auth.service;

import com.interactive_learning_portal.backend.config.JwtUtil;
import com.interactive_learning_portal.backend.auth.dto.*;
import com.interactive_learning_portal.backend.auth.entity.*;
import com.interactive_learning_portal.backend.auth.enums.*;
import com.interactive_learning_portal.backend.auth.repository.*;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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
    }

    // TEACHER REGISTRATION

    @Transactional
    public void registerTeacher(TeacherRegisterRequest req) {

        if (userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Teacher already exists");

        // USER
        User teacherUser = new User();
        teacherUser.setEmail(req.getEmail());
        teacherUser.setFullName(req.getFullName());
        teacherUser.setPasswordHash(encoder.encode(req.getPassword()));
        teacherUser.setStatus(UserStatus.PENDING);
        teacherUser.setEmailVerified(false);

        Role role = roleRepo.findByName("TEACHER");
        teacherUser.getRoles().add(role);

        userRepo.save(teacherUser);

        // TEACHER
        Teacher teacher = new Teacher();
        teacher.setUser(teacherUser);
        teacher.setVerificationStatus(VerificationStatus.PENDING);
        teacher.setQualification(req.getQualification());
        teacher.setSpecialization(req.getSpecialization());
        teacher.setExperienceYears(req.getExperienceYears());
        teacher.setBio(req.getBio());

        teacherRepository.save(teacher);
        //GENERATE OTP
        String otp = otpService.generateOtp(
                teacherUser,
                OtpPurpose.EMAIL_VERIFICATION
        );

        //SEND OTP EMAIL
        emailService.sendOtp(teacherUser.getEmail(), otp);

        System.out.println("Teacher OTP sent successfully");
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
    public void verifyOtp(VerifyOtpRequest request) {

        OtpVerification otp = otpRepo
                .findTopByIdentifierAndPurposeOrderByCreatedAtDesc(
                        request.getEmail(),
                        OtpPurpose.EMAIL_VERIFICATION
                )
                .orElseThrow(() -> new RuntimeException("OTP not found"));

        if (otp.getVerified())
            throw new RuntimeException("OTP already used");

        if (otp.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("OTP expired");

        if (!otp.getOtpCode().equals(request.getOtp()))
            throw new RuntimeException("Invalid OTP");

        if (!otp.getIdentifier().equals(request.getEmail()))
            throw new RuntimeException("OTP mismatch");

        User user = otp.getUser();

        // EMAIL VERIFIED
        user.setEmailVerified(true);
        user.setStatus(UserStatus.ACTIVE);
        userRepo.save(user);

        System.out.println("Verify OTP Success");

        //CHECK ROLES ONLY ONCE
        boolean isTeacher = user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("TEACHER"));

        boolean isStudent = user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("STUDENT"));

        // TEACHER → SEND ADMIN APPROVAL MAIL
        if (isTeacher) {

            System.out.println("Teacher email verified → notifying admin");

            Teacher teacher = teacherRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            sendTeacherApprovalRequestToAdmin(teacher);
        }
        // STUDENT → CREATE PARENT
        if (isStudent) {

            System.out.println("Student Detected");

            Student student = studentRepo.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            createParentAccountIfNotExists(student);
        }

        otp.setVerified(true);
        otpRepo.save(otp);
    }
    // LOGIN (JWT AUTHENTICATION)
    public LoginResponse login(LoginRequest request) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (Exception e) {
            throw new RuntimeException("Invalid email or password");
        }

        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!Boolean.TRUE.equals(user.getEmailVerified()))
            throw new RuntimeException("Please verify email first");

        if (user.getStatus() != UserStatus.ACTIVE)
            throw new RuntimeException("Account not active");

        String role = user.getRoles()
                .stream()
                .findFirst()
                .map(Role::getName)
                .orElseThrow(() -> new RuntimeException("User role not assigned"));

        // Teacher approval check
        if (role.equalsIgnoreCase("TEACHER")) {

            Teacher teacher = teacherRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Teacher profile missing"));

            if (teacher.getVerificationStatus() != VerificationStatus.APPROVED)
                throw new RuntimeException("Teacher not approved by admin");
        }

        String token = jwtUtil.generateToken(user.getEmail(), role);

        String redirect;

        switch (role.toUpperCase()) {

            case "STUDENT":
                redirect = "/student/dashboard";
                break;

            case "TEACHER":
                redirect = "/teacher/dashboard";
                break;

            case "ADMIN":
                redirect = "/admin/dashboard";
                break;

            case "PARENT":
                redirect = "/parent/dashboard";
                break;

            default:
                redirect = "/login";
        }

        return new LoginResponse(token, role, redirect);
    }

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
    private String generateParentPassword() {
        int number = 10000000 + new java.util.Random().nextInt(90000000);
        return String.valueOf(number);
    }

    private void createParentAccountIfNotExists(Student student) {

        System.out.println("Entered parent method");

        String parentEmail = student.getParentEmail();
        String parentName = student.getParentName();

        User parentUser;

        // generate password
        String rawPassword =
                String.format("%08d", new java.util.Random().nextInt(100000000));

        // CHECK IF PARENT EXISTS
        if (userRepo.existsByEmail(parentEmail)) {

            System.out.println("Parent exists → updating account");

            parentUser = userRepo.findByEmail(parentEmail)
                    .orElseThrow(() -> new RuntimeException("Parent not found"));

        } else {

            System.out.println("Creating new parent");

            parentUser = new User();
            parentUser.setEmail(parentEmail);
            parentUser.setFullName(parentName);

            // SET REQUIRED FIELDS BEFORE SAVE
            parentUser.setPasswordHash(encoder.encode(rawPassword));
            parentUser.setEmailVerified(true);
            parentUser.setStatus(UserStatus.ACTIVE);

            Role role = roleRepo.findByName("PARENT");
            parentUser.getRoles().add(role);

            // SAVE ONLY AFTER ALL FIELDS SET
            userRepo.save(parentUser);

            Parent parent = new Parent();
            parent.setUser(parentUser);
            parentRepo.save(parent);
        }
        // ENSURE ACCOUNT ACTIVE
        parentUser.setEmailVerified(true);
        parentUser.setStatus(UserStatus.ACTIVE);

        // ENSURE ROLE EXISTS
        Role parentRole = roleRepo.findByName("PARENT");
        if (parentUser.getRoles().stream()
                .noneMatch(r -> r.getName().equalsIgnoreCase("PARENT"))) {

            parentUser.getRoles().add(parentRole);
        }

        // UPDATE PASSWORD (for existing parent)
        parentUser.setPasswordHash(encoder.encode(rawPassword));
        userRepo.save(parentUser);

        // SEND EMAIL
        System.out.println("Sending parent credentials email");

        emailService.sendEmail(
                parentEmail,
                "Parent Account Credentials",
                "Parent account ready.\n\n"
                        + "Email: " + parentEmail
                        + "\nPassword: " + rawPassword
        );

        System.out.println("Parent email sent successfully");
    }
    public String changePassword(Long userId,
                                 ChangePasswordRequest request) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // check old password
        if (!encoder.matches(
                request.getOldPassword(),
                user.getPasswordHash())) {

            throw new RuntimeException("Old password incorrect");
        }

        // confirm password check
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
}