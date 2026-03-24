/**
 * Author: B Tejaswini
 * Description: WebSocket handling for liveclass realtime features.
 */

package com.interactive_learning_portal.backend.liveclass.realtime;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
// Feature: Liveclass module component
public class LiveClassWebSocketConfig implements WebSocketConfigurer {

// Section: Fields and dependencies

    private final LiveClassWebSocketHandler handler;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveClassWebSocketHandler handler
 * Output: Instance of class
 */
    public LiveClassWebSocketConfig(LiveClassWebSocketHandler handler) {
        this.handler = handler;
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketHandlerRegistry registry
 * Output: void
 */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/live-classes").setAllowedOrigins("*");
    }
}

