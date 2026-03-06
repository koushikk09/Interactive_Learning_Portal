package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.service.LiveKitTokenService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/livekit")
@CrossOrigin
public class LiveKitController {

    private final LiveKitTokenService tokenService;

    public LiveKitController(LiveKitTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @GetMapping("/token")
    public Map<String, String> issueToken(@RequestParam Long classId,
                                          @RequestParam String roomId,
                                          @RequestParam String userId,
                                          @RequestParam String userName,
                                          @RequestParam String role,
                                          @RequestHeader(value = "X-User-Id", required = false) Long actorUserId,
                                          @RequestHeader(value = "X-User-Role", required = false) String actorRole) {
        String token = tokenService.issueToken(classId, roomId, userId, userName, role, actorUserId, actorRole);
        return Map.of(
                "url", tokenService.getLiveKitUrl(),
                "token", token,
                "identity", tokenService.buildIdentity(userId, role)
        );
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return tokenService.health();
    }
}
