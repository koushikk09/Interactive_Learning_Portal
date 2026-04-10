package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.dto.*;
import com.interactive_learning_portal.backend.authnotes.entity.*;
import com.interactive_learning_portal.backend.authnotes.enums.*;
import com.interactive_learning_portal.backend.authnotes.repository.*;
import com.interactive_learning_portal.backend.config.JwtUtil;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import jakarta.mail.Session;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final StudentRepository studentRepo;
    private final TeacherRepository teacherRepo;
    private final AdminRepository adminRepo;
    private final VerificationTokenRepository verificationTokenRepo;
    private final PasswordResetTokenRepository tokenRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final ParentRepository parentRepo;
    private final ParentStudentMappingRepository mappingRepo;
    private SubjectRepository subjectRepo;

    private String generatePassword() {

        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String symbols = "@#$%&*!";

        String allChars = upper + lower + numbers + symbols;

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        // ensure at least one from each category
        password.append(upper.charAt(random.nextInt(upper.length())));
        password.append(lower.charAt(random.nextInt(lower.length())));
        password.append(numbers.charAt(random.nextInt(numbers.length())));
        password.append(symbols.charAt(random.nextInt(symbols.length())));

        // remaining characters
        for (int i = 4; i < 12; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        return password.toString();
    }

    // CREATE TOKEN
    private String createToken(User user) {

        String token = UUID.randomUUID().toString();


        VerificationToken vt = new VerificationToken();
        vt.setUser(user);
        vt.setToken(token);
        vt.setVerified(false);
        vt.setExpiresAt(LocalDateTime.now().plusMinutes(30));

        verificationTokenRepo.save(vt);

        return token;
    }

    private void sendVerificationMail(String email, String token){

        String link =
                "http://localhost:8080/api/auth/verify-email?token=" + token;

        emailService.sendEmail(
                email,
                "Verify Account",
                "Click to verify:\n\n" + link
        );
    }

    //  STUDENT REGISTER
    @Transactional
    public void registerStudent(StudentRegisterRequest req){

        User existingUser=userRepo.findByEmail(req.getEmail()).orElse(null);
        if(existingUser!=null){
            if(Boolean.TRUE.equals(existingUser.getEmailVerified())){
                throw new RuntimeException("ACCOUNT_EXISTS");
            }
            verificationTokenRepo.deleteByUser(existingUser);

            String token = createToken(existingUser);
            System.out.println("New Token :"+token);
            sendVerificationMail(existingUser.getEmail(), token);

            return;
        }



        User user = new User();
        user.setEmail(req.getEmail());
        user.setFullName(req.getFullName());
        user.setPasswordHash("TEMP");
        user.setStatus(UserStatus.PENDING);
        user.setEmailVerified(false);

        user.getRoles().add(roleRepo.findByName("STUDENT"));
        userRepo.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setParentName(req.getParentName());
        student.setParentEmail(req.getParentEmail());
        student.setDateOfBirth(req.getDateOfBirth());
        student.setGradeLevel(req.getGradeLevel());

        studentRepo.save(student);
        String token = createToken(user);
        sendVerificationMail(user.getEmail(), token);
    }

    private void createParentAccountAfterStudentVerification(Student student) {

        String parentEmail = student.getParentEmail();
        String parentName = student.getParentName();

        Parent parent;

        // If Parent already exists
        if (userRepo.existsByEmail(parentEmail)) {

            User existingUser = userRepo.findByEmail(parentEmail).orElseThrow();

            parent = parentRepo.findByUserId(existingUser.getId())
                    .orElseGet(()->{
                        Parent newParent=new Parent();
                        newParent.setUser(existingUser);
                        return parentRepo.save(newParent);
                    });

        } else {

            // CREATE NEW PARENT
            String rawPassword = generatePassword();

            User parentUser = new User();
            parentUser.setEmail(parentEmail);
            parentUser.setFullName(parentName);
            parentUser.setPasswordHash(encoder.encode(rawPassword));
            parentUser.setEmailVerified(true);
            parentUser.setStatus(UserStatus.ACTIVE);
            parentUser.getRoles().add(roleRepo.findByName("PARENT"));

            userRepo.save(parentUser);

            parent = new Parent();
            parent.setUser(parentUser);
            parentRepo.save(parent);

            emailService.sendEmail(
                    parentEmail,
                    "Parent Account Created",
                    "Email: " + parentEmail +
                            "\nPassword: " + rawPassword
            );
        }


        ParentStudentMapping mapping = new ParentStudentMapping();
        mapping.setParentId(parent.getId());
        mapping.setStudentId(student.getId());

        mappingRepo.save(mapping);
    }

    // TEACHER REGISTER
    @Transactional
    public String registerTeacher(TeacherRegisterRequest req){

        if(userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Teacher exists");

        User user = new User();
        user.setEmail(req.getEmail());
        user.setFullName(req.getFullName());
        user.setPasswordHash("TEMP");
        user.setStatus(UserStatus.PENDING);
        user.setEmailVerified(false);

        user.getRoles().add(roleRepo.findByName("TEACHER"));
        userRepo.save(user);

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher.setVerificationStatus(VerificationStatus.PENDING);
        teacher.setQualification(req.getQualification());
        teacher.setExperienceYears(req.getExperienceYears());
        teacher.setBio(req.getBio());

        List<Subject> subjects= subjectRepo.findAllById(req.getSubjectIds());

        if(subjects.isEmpty()){
            throw new RuntimeException("Invalid subjects selected");
        }

        teacher.setSubjects(subjects);
        teacherRepo.save(teacher);
        String token = createToken(user);
        sendVerificationMail(user.getEmail(), token);
        return "Verification link sent to mail, please verify !";
    }

    // ADMIN REGISTER
    @Transactional
    public void registerAdmin(AdminRegisterRequest req){

        User admin = new User();
        admin.setEmail(req.getEmail());
        admin.setFullName(req.getFullName());
        admin.setPasswordHash(encoder.encode(req.getPassword()));
        admin.setStatus(UserStatus.ACTIVE);
        admin.setEmailVerified(true);

        admin.getRoles().add(roleRepo.findByName("ADMIN"));
        userRepo.save(admin);

        Admin a = new Admin();
        a.setUser(admin);
        adminRepo.save(a);
    }

    private void sendTeacherApprovalRequestToAdmin(Teacher teacher) {

        // get all admins
        var admins = adminRepo.findAll();

        for (Admin admin : admins) {

            String approveLink =
                    "http://localhost:8080/api/admin/teacher/action?teacherId="
                            + teacher.getId() + "&action=APPROVE";

            String rejectLink =
                    "http://localhost:8080/api/admin/teacher/action?teacherId="
                            + teacher.getId() + "&action=REJECT";

            String message =
                    "New Teacher Registration Request\n\n" +
                            "Name: " + teacher.getUser().getFullName() + "\n" +
                            "Email: " + teacher.getUser().getEmail() + "\n\n" +
                            "Approve Teacher:\n" + approveLink + "\n\n" +
                            "Reject Teacher:\n" + rejectLink;

            emailService.sendEmail(
                    admin.getUser().getEmail(),
                    "Teacher Approval Required",
                    message
            );
        }
    }
    @Transactional
    public void activateTeacherAccount(Long teacherId){

        Teacher teacher =
                teacherRepo.findById(teacherId)
                        .orElseThrow();

        teacher.setVerificationStatus(VerificationStatus.APPROVED);

        User user = teacher.getUser();

        String rawPassword = generatePassword();

        user.setPasswordHash(encoder.encode(rawPassword));
        user.setStatus(UserStatus.ACTIVE);

        userRepo.save(user);
        teacherRepo.save(teacher);

        String message =
                "🎉 Congratulations!\n\n" +
                        "Your account has been approved by admin.\n\n" +
                        "Login Details:\n" +
                        "Email: " + user.getEmail() + "\n" +
                        "Password: " + rawPassword + "\n\n" +
                        "👉 Login here:\n" +
                        "http://localhost:4200/login\n\n" +
                        "Please change your password after login.";

        emailService.sendEmail(
                user.getEmail(),
                "🎉 Account Approved - Login Details",
                message
        );
    }

    // ================= VERIFY EMAIL =================
    @Transactional
    public String verifyEmail(String token){

        VerificationToken verificationToken =
                verificationTokenRepo.findByToken(token)
                        .orElseThrow(() ->
                                new RuntimeException("Invalid link"));

        System.out.println("verifying token : "+verificationToken);

        // check expiry
        if (verificationToken.getExpiresAt()
                .isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Link expired");
        }

        User user = verificationToken.getUser();

        String role =
                user.getRoles().iterator().next().getName();

        // mark token used
        verificationToken.setVerified(true);
        verificationTokenRepo.save(verificationToken);

        user.setEmailVerified(true);

        // STUDENT
        if (role.equals("STUDENT")) {

            String rawPassword = generatePassword();

            user.setPasswordHash(encoder.encode(rawPassword));
            user.setStatus(UserStatus.ACTIVE);
            userRepo.save(user);

            emailService.sendEmail(
                    user.getEmail(),
                    "Student Account Activated",
                    "Password: " + rawPassword
            );

            // create parent after verification
            Student student =
                    studentRepo.findByUserId(user.getId())
                            .orElseThrow();

            createParentAccountAfterStudentVerification(student);

            return "STUDENT";
        }

        // TEACHER
        if (role.equals("TEACHER")) {

            userRepo.save(user);

            Teacher teacher =
                    teacherRepo.findByUser(user)
                            .orElseThrow();

            sendTeacherApprovalRequestToAdmin(teacher);

            return "TEACHER";
        }

        return "Verification completed.";
    }

    public String resendVerificationEmail(String email){
        User user=userRepo.findByEmail(email)
                .orElseThrow(()->new RuntimeException("User not found"));
        if(Boolean.TRUE.equals(user.getEmailVerified())){
            throw new RuntimeException("Email already verified");
        }
        verificationTokenRepo.deleteByUser(user);
        String token=createToken(user);
        sendVerificationMail(user.getEmail(),token);
        return "Verification email sent successfully";
    }

    //LOGIN
    public LoginResponse login(LoginRequest request){
        long totalStart=System.currentTimeMillis();
        long authStart=System.currentTimeMillis();
        try {

            User user = userRepo.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (!encoder.matches(request.getPassword(), user.getPasswordHash())) {
                throw new RuntimeException("Incorrect password");
            }

        } catch (BadCredentialsException e) {

            throw new RuntimeException("Incorrect password, please try again");

        }

        System.out.println("Auth Time: " + (System.currentTimeMillis() - authStart));


        long dbStart = System.currentTimeMillis();
        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow();

//        HttpServletRequest httpRequest=((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
//
//        String sessionFromHeader = getSessionFromHeader(httpRequest);
//
//        //  CHECK MULTI LOGIN
//        if(user.getActiveSessionId()!=null &&
//                !user.getActiveSessionId().equals(sessionFromHeader)){
//
//            return new LoginResponse("ALREADY_LOGGED_IN",null,null);
//        }
//
//        //  SAME TAB LOGIN ALLOWED
//        String sessionId =
//                sessionFromHeader!=null ? sessionFromHeader : UUID.randomUUID().toString();

        long restStart=System.currentTimeMillis();
        String sessionId=UUID.randomUUID().toString();
        user.setActiveSessionId(sessionId);
        user.setLastActivityTime(LocalDateTime.now());
        userRepo.save(user);

        String role =
                user.getRoles().iterator().next().getName();

        String token =
                jwtUtil.generateToken(user.getId(), role,sessionId);

        System.out.println("Rest Time: " + (System.currentTimeMillis() - restStart));
        System.out.println("TOTAL Time: " + (System.currentTimeMillis() - totalStart));

        String redirectUrl;
        switch (role) {
            case "STUDENT":
                redirectUrl = "/dashboard/student";
                break;

            case "TEACHER":
                redirectUrl = "/dashboard/teacher";
                break;

            case "ADMIN":
                redirectUrl = "/dashboard/admin";
                break;

            case "PARENT":
                redirectUrl = "/dashboard/parent";
                break;

            default:
                redirectUrl = "/dashboard";
        }
        return new LoginResponse(token, role, redirectUrl);
    }
    //helper method to get session_id from cookie
    private String getSessionFromHeader(HttpServletRequest request){

        String header = request.getHeader("Authorization");

        if(header!=null && header.startsWith("Bearer ")){
            try{
                String token = header.substring(7);
                return jwtUtil.extractSessionId(token);
            }catch(Exception e){
                return null;
            }
        }
        return null;
    }
    //Force login
    public LoginResponse forceLogin(LoginRequest request){
        User user=userRepo.findByEmail(request.getEmail()).orElseThrow();
        String sessionId=UUID.randomUUID().toString();
        user.setActiveSessionId(sessionId);
        user.setLastActivityTime(LocalDateTime.now());
        userRepo.save(user);
        String role=user.getRoles().iterator().next().getName();
        String token=jwtUtil.generateToken(user.getId(),role,sessionId);
        return new LoginResponse("SUCCESS",token,"/dashboard");
    }
    //FORGOT PASSWORD
    @Transactional
    public String forgotPassword(String email){

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setEmail(email);
        resetToken.setToken(token);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(15));
        resetToken.setUsed(false);

        tokenRepo.deleteByExpiryDateBefore(LocalDateTime.now());
        tokenRepo.save(resetToken);

        String link =
                "http://localhost:4200/reset-password?token=" + token;

        emailService.sendEmail(
                email,
                "Reset Password",
                "Click below link to reset password:\n\n" + link
        );

        return "Reset link sent";
    }

    // RESET PASSWORD
    @Transactional
    public String resetPassword(ResetPasswordRequest req){

        PasswordResetToken token =
                tokenRepo.findByToken(req.getToken())
                        .orElseThrow(() ->
                                new RuntimeException("Invalid link"));

        if(token.isUsed())
            throw new RuntimeException("Link already used");

        if(token.getExpiryDate().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Link expired");

        if(!req.getNewPassword().equals(req.getConfirmPassword()))
            throw new RuntimeException("Passwords mismatch");

        User user = userRepo.findByEmail(token.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPasswordHash(
                encoder.encode(req.getNewPassword())
        );

        userRepo.save(user);

        token.setUsed(true);
        tokenRepo.save(token);

        return "Password reset successful";
    }
    //change password
    public String changePassword(Long userId,
                                 ChangePasswordRequest req){

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // check old password
        if(!encoder.matches(req.getOldPassword(),
                user.getPasswordHash())) {

            throw new RuntimeException("Old password incorrect");
        }

        // confirm password match
        if(!req.getNewPassword()
                .equals(req.getConfirmPassword())) {

            throw new RuntimeException("Passwords do not match");
        }

        // prevent same password reuse (optional best practice)
        if(encoder.matches(req.getNewPassword(),
                user.getPasswordHash())) {

            throw new RuntimeException("New password cannot be same as old password");
        }

        user.setPasswordHash(
                encoder.encode(req.getNewPassword())
        );

        userRepo.save(user);

        return "Password changed successfully";
    }
    public ProfileResponse getMyProfile(Long userId){

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProfileResponse res = new ProfileResponse();

        res.setId(user.getId());
        res.setFullName(user.getFullName());
        res.setEmail(user.getEmail());
        res.setProfileImageUrl(user.getProfileImageUrl());

        String role = user.getRoles().iterator().next().getName();
        res.setRole(role);

        // ================= STUDENT =================
        if ("STUDENT".equals(role)) {
            studentRepo.findByUserId(userId).ifPresent(s -> {
                res.setStudentId(s.getId());
                res.setParentName(s.getParentName());
                res.setParentEmail(s.getParentEmail());
                res.setDateOfBirth(s.getDateOfBirth());
                res.setGradeLevel(s.getGradeLevel());
            });
        }

        // ================= PARENT =================
        else if ("PARENT".equals(role)) {
            parentRepo.findByUserId(userId).ifPresent(p -> {
                res.setParentId(p.getId());
            });
        }

        // ================= TEACHER (FIXED 🔥) =================
        else if ("TEACHER".equals(role)) {

            Teacher t = teacherRepo.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            res.setTeacherId(t.getId());
            res.setQualification(t.getQualification());

            // ✅ FINAL SUBJECT FIX
            List<String> subjectNames = (t.getSubjects() != null && !t.getSubjects().isEmpty())
                    ? t.getSubjects().stream()
                    .map(Subject::getName)
                    .toList()
                    : List.of();

            res.setSubjects(subjectNames);

            res.setExperienceYears(t.getExperienceYears());
            res.setBio(t.getBio());
        }

        // ================= ADMIN =================
        else if ("ADMIN".equals(role)) {
            adminRepo.findByUserId(userId).ifPresent(a -> {
                res.setAdminId(a.getId());
            });
        }

        return res;
    }
}
