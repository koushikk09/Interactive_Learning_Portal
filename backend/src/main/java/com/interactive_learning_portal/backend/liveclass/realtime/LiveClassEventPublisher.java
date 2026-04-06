package com.interactive_learning_portal.backend.liveclass.realtime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class LiveClassEventPublisher {

    private final LiveClassWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper;

    public LiveClassEventPublisher(LiveClassWebSocketHandler webSocketHandler,
                                   ObjectMapper objectMapper) {
        this.webSocketHandler = webSocketHandler;
        this.objectMapper = objectMapper;
    }

    public void publish(String type, Long liveClassId) {
        Map<String, Object> event = new HashMap<>();
        event.put("event", type);
        event.put("liveClassId", liveClassId);
        event.put("timestamp", LocalDateTime.now().toString());

        try {
            webSocketHandler.broadcast(objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException ignored) {
        }
    }
}

