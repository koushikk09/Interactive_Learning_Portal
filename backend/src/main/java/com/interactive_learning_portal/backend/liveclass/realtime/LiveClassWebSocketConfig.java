package com.interactive_learning_portal.backend.liveclass.realtime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class LiveClassWebSocketConfig implements WebSocketConfigurer {

    private final LiveClassWebSocketHandler handler;

    // Same property as CORS so origins stay in sync
    @Value("${cors.allowed-origins:http://localhost:4200,http://localhost:3000,http://localhost:5173}")
    private String allowedOrigins;

    public LiveClassWebSocketConfig(LiveClassWebSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        String[] origins = allowedOrigins.split(",");
        // SockJS fallback disabled — Angular uses native WebSocket
        registry.addHandler(handler, "/ws/live-classes")
                .setAllowedOrigins(origins);
    }
}