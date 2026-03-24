/**
 * Author: B Tejaswini
 * Description: WebSocket handling for liveclass realtime features.
 */

package com.interactive_learning_portal.backend.liveclass.realtime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
// Feature: Liveclass module component
public class LiveClassEventPublisher {

// Section: Fields and dependencies

    private final LiveClassWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveClassWebSocketHandler webSocketHandler, ObjectMapper objectMapper
 * Output: Instance of class
 */
    public LiveClassEventPublisher(LiveClassWebSocketHandler webSocketHandler,
                                   ObjectMapper objectMapper) {
        this.webSocketHandler = webSocketHandler;
        this.objectMapper = objectMapper;
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: String type, Long liveClassId
 * Output: void
 */
    public void publish(String type, Long liveClassId) {
        Map<String, Object> event = new HashMap<>();
        event.put("type", type);
        event.put("liveClassId", liveClassId);
        event.put("timestamp", LocalDateTime.now().toString());

        try {
            webSocketHandler.broadcast(objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException ignored) {
        }
    }
}

