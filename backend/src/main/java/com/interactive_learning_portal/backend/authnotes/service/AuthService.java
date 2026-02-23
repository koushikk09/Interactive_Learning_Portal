package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.dto.AdminRegisterRequest;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.repository.AdminRepository;
import com.interactive_learning_portal.backend.authnotes.dto.StudentRegisterRequest;
import com.interactive_learning_portal.backend.authnotes.dto.TeacherRegisterRequest;
import com.interactive_learning_portal.backend.authnotes.entity.*;
import com.interactive_learning_portal.backend.authnotes.enums.UserStatus;
import com.interactive_learning_portal.backend.authnotes.enums.VerificationStatus;
import com.interactive_learning_portal.backend.authnotes.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final StudentRepository studentRepo;
    private final ParentRepository parentRepo;
    private final AdminRepository adminRepository;
    private final PasswordEncoder encoder;
    private final TeacherRepository teacherRepository;
    public void registerStudent(StudentRegisterRequest req){
        if(userRepo.existsByEmail(req.email))
            throw new RuntimeException("Student already exists");
        User studentUser = new User();
        studentUser.setEmail(req.email);
        studentUser.setFullName(req.fullName);
        studentUser.setPasswordHash(encoder.encode(req.password));
        studentUser.setStatus(UserStatus.ACTIVE);
        studentUser.setEmailVerified(true);

        Role studentRole = roleRepo.findByName("STUDENT");
        studentUser.getRoles().add(studentRole);
        userRepo.save(studentUser);
        Student student=new Student();
        student.setUser(studentUser);
        student.setParentName(req.parentName);
        student.setParentEmail(req.parentEmail);
        student.setDateOfBirth(req.dateOfBirth);
        student.setGradeLevel(req.gradeLevel);
        studentRepo.save(student);

        if(!userRepo.existsByEmail(req.parentEmail)){
            User parentUser=new User();
            parentUser.setEmail(req.parentEmail);
            parentUser.setFullName(req.parentName);
            parentUser.setPasswordHash(
                    encoder.encode("Temp@123"));
            parentUser.setStatus(UserStatus.PENDING);
            Role parentRole = roleRepo.findByName("PARENT");
            parentUser.getRoles().add(parentRole);
            userRepo.save(parentUser);
            Parent parent = new Parent();
            parent.setUser(parentUser);
            parentRepo.save(parent);
        }
    }

    public void registerTeacher(TeacherRegisterRequest req){

        if(userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Teacher already exists");

        User teacherUser = new User();
        teacherUser.setEmail(req.getEmail());
        teacherUser.setFullName(req.getFullName());
        teacherUser.setPasswordHash(
                encoder.encode(req.getPassword()));
        teacherUser.setStatus(UserStatus.PENDING);
        teacherUser.setEmailVerified(false);
        Role teacherRole = roleRepo.findByName("TEACHER");
        teacherUser.getRoles().add(teacherRole);
        userRepo.save(teacherUser);
        Teacher teacher = new Teacher();
        teacher.setUser(teacherUser);
        teacher.setVerificationStatus(VerificationStatus.PENDING);
        teacher.setQualification(req.getQualification());
        teacher.setSpecialization(req.getSpecialization());
        teacher.setExperienceYears(req.getExperienceYears());
        teacher.setBio(req.getBio());

        teacherRepository.save(teacher);
    }
    public void registerAdmin(AdminRegisterRequest req){

        if(userRepo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Admin already exists");
        User adminUser = new User();
        adminUser.setEmail(req.getEmail());
        adminUser.setFullName(req.getFullName());
        adminUser.setPasswordHash(
                encoder.encode(req.getPassword()));
        adminUser.setStatus(UserStatus.ACTIVE);
        adminUser.setEmailVerified(true);
        Role adminRole = roleRepo.findByName("ADMIN");
        adminUser.getRoles().add(adminRole);
        userRepo.save(adminUser);
        Admin admin = new Admin();
        admin.setUser(adminUser);
        adminRepository.save(admin);
    }
}
