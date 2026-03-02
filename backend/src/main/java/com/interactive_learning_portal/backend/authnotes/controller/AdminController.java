package com.interactive_learning_portal.backend.authnotes.controller;

import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.enums.VerificationStatus;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.service.AuthService;
import com.interactive_learning_portal.backend.authnotes.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TeacherRepository teacherRepository;
    private final EmailService emailService;
    private final AuthService authService;

    @GetMapping("/teacher/action")
    public String teacherAction(
            @RequestParam Long teacherId,
            @RequestParam String action) {

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        String teacherEmail = teacher.getUser().getEmail();


        // APPROVE
        if ("APPROVE".equalsIgnoreCase(action)) {

            authService.activateTeacherAccount(teacherId);

            return "Teacher Approved Successfully";

        }


        // REJECT
        if ("REJECT".equalsIgnoreCase(action)) {

            teacher.setVerificationStatus(VerificationStatus.REJECTED);
            teacherRepository.save(teacher);

            // SEND REJECTION MAIL
            emailService.sendEmail(
                    teacherEmail,
                    "Teacher Registration Rejected",
                    "We are sorry.\n" +
                            "Your teacher registration request was not approved by admin."
            );

            return "Teacher Rejected Successfully";
        }

        return "Invalid action";
    }
}