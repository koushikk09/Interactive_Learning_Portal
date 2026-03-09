package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.service.LiveKitTokenService;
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

    public RoleBasedLiveKitController(LiveKitTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @GetMapping("/api/teacher/livekit/token")
    public Map<String, String> issueTeacherToken(@RequestParam Long classId,
                                                 @RequestParam String roomId,
                                                 @RequestParam String userId,
                                                 @RequestParam String userName,
                                                 @RequestHeader(value = "X-User-Id", required = false) Long actorUserId,
                                                 @RequestHeader(value = "X-User-Role", required = false) String actorRole) {
        String role = "teacher";
        String token = tokenService.issueToken(classId, roomId, userId, userName, role, actorUserId, actorRole);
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
                                                 @RequestHeader(value = "X-User-Id", required = false) Long actorUserId,
                                                 @RequestHeader(value = "X-User-Role", required = false) String actorRole) {
        String role = "student";
        String token = tokenService.issueToken(classId, roomId, userId, userName, role, actorUserId, actorRole);
        return Map.of(
                "url", tokenService.getLiveKitUrl(),
                "token", token,
                "identity", tokenService.buildIdentity(userId, role)
        );
    }
}
