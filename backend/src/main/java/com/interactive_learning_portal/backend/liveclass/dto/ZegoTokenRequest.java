package com.interactive_learning_portal.backend.liveclass.dto;

public class ZegoTokenRequest {

    private String roomId;
    private String userId;
    private String userName;
    private String role;
    private Integer effectiveTimeInSeconds;

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getEffectiveTimeInSeconds() {
        return effectiveTimeInSeconds;
    }

    public void setEffectiveTimeInSeconds(Integer effectiveTimeInSeconds) {
        this.effectiveTimeInSeconds = effectiveTimeInSeconds;
    }
}

