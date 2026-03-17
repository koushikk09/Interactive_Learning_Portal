package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.service.LiveKitTokenService;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.security.TeacherAuthGuard;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin
public class RoleBasedLiveKitController {

    private final LiveKitTokenService tokenService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;

    public RoleBasedLiveKitController(LiveKitTokenService tokenService,
                                      TeacherAuthGuard teacherAuthGuard,
                                      StudentAuthGuard studentAuthGuard) {
        this.tokenService = tokenService;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
    }

    @GetMapping("/api/teacher/livekit/token")
    public Map<String, String> issueTeacherToken(@RequestParam Long classId,
                                                 @RequestParam String roomId,
                                                 @RequestParam String userId,
                                                 @RequestParam String userName,
                                                 HttpServletRequest request) {
        User actor = teacherAuthGuard.requireTeacher(request);
        String role = "teacher";
        String token = tokenService.issueToken(classId, roomId, userId, userName, role, actor.getId(), role);
        return Map.of(
                "url", tokenService.getLiveKitUrl(),
                "token", token,
                "identity", tokenService.buildIdentity(userId, role)
        );
    }

    @GetMapping("/api/student/livekit/token")
    public Map<String, String> issueStudentToken(@RequestParam Long classId,
                                                 @RequestParam String roomId,
                                                 @RequestParam String userId,
                                                 @RequestParam String userName,
                                                 HttpServletRequest request) {
        User actor = studentAuthGuard.requireStudent(request);
        String role = "student";
        String token = tokenService.issueToken(classId, roomId, userId, userName, role, actor.getId(), role);
        return Map.of(
                "url", tokenService.getLiveKitUrl(),
                "token", token,
                "identity", tokenService.buildIdentity(userId, role)
        );
    }
}
