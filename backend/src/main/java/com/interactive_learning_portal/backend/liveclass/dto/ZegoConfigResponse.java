package com.interactive_learning_portal.backend.liveclass.dto;

public class ZegoConfigResponse {

    private long appId;
    private String serverUrl;

    public ZegoConfigResponse() {
    }

    public ZegoConfigResponse(long appId, String serverUrl) {
        this.appId = appId;
        this.serverUrl = serverUrl;
    }

    public long getAppId() {
        return appId;
    }

    public void setAppId(long appId) {
        this.appId = appId;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }
}

