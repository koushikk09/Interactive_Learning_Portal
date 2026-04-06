package com.interactive_learning_portal.backend.liveclass.realtime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import java.util.Arrays;

@Configuration
@EnableWebSocket
public class LiveClassWebSocketConfig implements WebSocketConfigurer {

    private final LiveClassWebSocketHandler handler;
    private final String allowedOrigins;

    public LiveClassWebSocketConfig(
            LiveClassWebSocketHandler handler,
            @Value("${cors.allowed-origins:*}") String allowedOrigins
    ) {
        this.handler = handler;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        String[] origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isBlank())
                .toArray(String[]::new);

        if (origins.length == 0 || (origins.length == 1 && "*".equals(origins[0]))) {
            registry.addHandler(handler, "/ws/live-classes").setAllowedOriginPatterns("*");
            return;
        }

        registry.addHandler(handler, "/ws/live-classes").setAllowedOrigins(origins);
    }
}

