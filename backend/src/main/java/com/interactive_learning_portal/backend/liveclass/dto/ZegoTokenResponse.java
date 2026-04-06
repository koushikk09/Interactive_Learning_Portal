package com.interactive_learning_portal.backend.liveclass.dto;

public class ZegoTokenResponse {

    private String token;

    public ZegoTokenResponse() {
    }

    public ZegoTokenResponse(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

