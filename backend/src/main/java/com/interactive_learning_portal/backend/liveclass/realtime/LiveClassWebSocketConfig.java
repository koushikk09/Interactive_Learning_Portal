package com.interactive_learning_portal.backend.liveclass.realtime;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class LiveClassWebSocketConfig implements WebSocketConfigurer {

    private final LiveClassWebSocketHandler handler;

    public LiveClassWebSocketConfig(LiveClassWebSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/live-classes").setAllowedOrigins("*");
    }
}

