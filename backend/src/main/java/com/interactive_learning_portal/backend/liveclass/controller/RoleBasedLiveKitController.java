/**
 * Author: B Tejaswini
 * Description: Handles LiveKit token APIs for teachers and students.
 */

package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.service.LiveKitTokenService;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.security.TeacherAuthGuard;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.interactive_learning_portal.backend.liveclass.dto.LiveKitTokenRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin
// Feature: Liveclass module component
public class RoleBasedLiveKitController {

// Section: Fields and dependencies

    private final LiveKitTokenService tokenService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveKitTokenService tokenService, TeacherAuthGuard teacherAuthGuard, StudentAuthGuard studentAuthGuard
 * Output: Instance of class
 */
    public RoleBasedLiveKitController(LiveKitTokenService tokenService,
                                      TeacherAuthGuard teacherAuthGuard,
                                      StudentAuthGuard studentAuthGuard) {
        this.tokenService = tokenService;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
    }

/**
 * Purpose: Issues teacher token.
 * Inputs: Long classId, String roomId, String userId, String userName, HttpServletRequest request
 * Output: Map<String, String>
 */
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
                "url", tokenService.resolveLiveKitUrl(request),
                "token", token,
                "identity", tokenService.buildIdentity(userId, role)
        );
    }

/**
 * Purpose: Issues teacher token (POST).
 * Inputs: LiveKitTokenRequest body, HttpServletRequest request
 * Output: Map<String, String>
 */
    @PostMapping("/api/teacher/livekit/token")
    public Map<String, String> issueTeacherTokenPost(@org.springframework.web.bind.annotation.RequestBody LiveKitTokenRequest body,
                                                     HttpServletRequest request) {
        User actor = teacherAuthGuard.requireTeacher(request);
        String role = "teacher";
        String token = tokenService.issueToken(body.classId(), body.roomId(), body.userId(), body.userName(), role, actor.getId(), role);
        return Map.of(
                "url", tokenService.resolveLiveKitUrl(request),
                "token", token,
                "identity", tokenService.buildIdentity(body.userId(), role)
        );
    }

/**
 * Purpose: Issues student token.
 * Inputs: Long classId, String roomId, String userId, String userName, HttpServletRequest request
 * Output: Map<String, String>
 */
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
                "url", tokenService.resolveLiveKitUrl(request),
                "token", token,
                "identity", tokenService.buildIdentity(userId, role)
        );
    }

/**
 * Purpose: Issues student token (POST).
 * Inputs: LiveKitTokenRequest body, HttpServletRequest request
 * Output: Map<String, String>
 */
    @PostMapping("/api/student/livekit/token")
    public Map<String, String> issueStudentTokenPost(@org.springframework.web.bind.annotation.RequestBody LiveKitTokenRequest body,
                                                     HttpServletRequest request) {
        User actor = studentAuthGuard.requireStudent(request);
        String role = "student";
        String token = tokenService.issueToken(body.classId(), body.roomId(), body.userId(), body.userName(), role, actor.getId(), role);
        return Map.of(
                "url", tokenService.resolveLiveKitUrl(request),
                "token", token,
                "identity", tokenService.buildIdentity(body.userId(), role)
        );
    }
}
