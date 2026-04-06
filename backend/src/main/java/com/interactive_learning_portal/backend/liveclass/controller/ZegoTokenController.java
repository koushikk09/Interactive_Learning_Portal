package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.ZegoTokenRequest;
import com.interactive_learning_portal.backend.liveclass.dto.ZegoTokenResponse;
import com.interactive_learning_portal.backend.liveclass.dto.ZegoConfigResponse;
import com.interactive_learning_portal.backend.liveclass.service.ZegoTokenService;
import com.interactive_learning_portal.backend.liveclass.properties.ZegoProperties;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/zego")
@CrossOrigin
public class ZegoTokenController {

    private final ZegoTokenService tokenService;
    private final ZegoProperties properties;

    public ZegoTokenController(ZegoTokenService tokenService, ZegoProperties properties) {
        this.tokenService = tokenService;
        this.properties = properties;
    }

    @GetMapping("/config")
    public ZegoConfigResponse config() {
        return new ZegoConfigResponse(properties.getAppId(), properties.getServerUrl());
    }

    @PostMapping("/token")
    public ZegoTokenResponse generate(@RequestBody ZegoTokenRequest request) {
        String token = tokenService.generateRoomToken(
                request.getRoomId(),
                request.getUserId(),
                request.getRole(),
                request.getEffectiveTimeInSeconds()
        );
        return new ZegoTokenResponse(token);
    }
}

