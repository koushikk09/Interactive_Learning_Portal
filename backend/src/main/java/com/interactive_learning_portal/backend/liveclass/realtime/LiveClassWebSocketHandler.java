/**
 * Author: B Tejaswini
 * Description: WebSocket handling for liveclass realtime features.
 */

package com.interactive_learning_portal.backend.liveclass.realtime;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
// Feature: Liveclass module component
public class LiveClassWebSocketHandler extends TextWebSocketHandler {

// Section: Fields and dependencies

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: None
 * Output: Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
 */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: None
 * Output: Map<String, RoomState> rooms = new ConcurrentHashMap<>();
 */
    private final Map<String, RoomState> rooms = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: ObjectMapper objectMapper
 * Output: Instance of class
 */
    public LiveClassWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session
 * Output: void
 */
    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, CloseStatus status
 * Output: void
 */
    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        sessions.remove(session.getId());
        String roomId = asText(session.getAttributes().get("roomId"));
        if (roomId == null || roomId.isBlank()) {
            return;
        }
        RoomState room = rooms.get(roomId);
        if (room == null) {
            return;
        }

        room.clients.remove(session.getId());
        emitToRoom(roomId, "peer-left", mapOf("socketId", session.getId()));

        if (session.getId().equals(room.teacherSocketId)) {
            room.teacherSocketId = "";
            room.teacherId = "";
            room.broadcastStarted = false;
            emitToRoom(roomId, "broadcast-status", mapOf(
                    "started", false,
                    "teacherSocketId", ""
            ));
        }

        emitParticipants(roomId, room);
        if (room.clients.isEmpty()) {
            rooms.remove(roomId);
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, TextMessage message
 * Output: void
 */
    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) {
        JsonNode root;
        try {
            root = objectMapper.readTree(message.getPayload());
        } catch (Exception ignored) {
            return;
        }

        String event = text(root, "event");
        JsonNode payload = root.path("payload");
        if (event == null || event.isBlank()) {
            return;
        }

        switch (event) {
            case "join-room" -> onJoinRoom(session, payload);
            case "student-joined" -> onStudentJoined(session, payload);
            case "start-broadcast" -> onStartBroadcast(session, payload);
            case "stop-broadcast" -> onStopBroadcast(session, payload);
            case "webrtc-offer" -> onWebrtcOffer(session, payload);
            case "webrtc-answer" -> onWebrtcAnswer(session, payload);
            case "ice-candidate" -> onIceCandidate(session, payload);
            case "chat-message" -> onChatMessage(session, payload);
            case "poll-updated" -> onPollUpdated(session, payload);
            case "reaction" -> onReaction(session, payload);
            default -> {
                // ignore unknown events
            }
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: String message
 * Output: void
 */
    public void broadcast(String message) {
        TextMessage payload = new TextMessage(message);
        sessions.entrySet().removeIf(entry -> !entry.getValue().isOpen());
        for (WebSocketSession session : sessions.values()) {
            sendRaw(session, payload);
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onJoinRoom(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.isBlank()) {
            roomId = "class-" + session.getId();
        }

        String userId = trim(text(payload, "userId"));
        if (userId == null || userId.isBlank()) {
            userId = "guest-" + session.getId();
        }

        String userName = trim(text(payload, "userName"));
        if (userName == null || userName.isBlank()) {
            userName = "User";
        }

        String teacherId = trim(text(payload, "teacherId"));
        String role = "teacher".equalsIgnoreCase(text(payload, "role")) ? "teacher" : "student";

        RoomState room = rooms.computeIfAbsent(roomId, key -> new RoomState());
        if ("teacher".equals(role)) {
            if (room.teacherSocketId != null && !room.teacherSocketId.isBlank() && !room.teacherSocketId.equals(session.getId())) {
                emitToSession(session, "room-error", mapOf("message", "A teacher is already connected to this class."));
                return;
            }
            room.teacherSocketId = session.getId();
            room.teacherId = (teacherId == null || teacherId.isBlank()) ? userId : teacherId;
        }

        session.getAttributes().put("roomId", roomId);
        session.getAttributes().put("role", role);

        room.clients.put(session.getId(), new ClientInfo(session.getId(), userId, userName, role));
        emitParticipants(roomId, room);

        emitToSession(session, "room-joined", mapOf(
                "roomId", roomId,
                "socketId", session.getId(),
                "role", role,
                "broadcastStarted", room.broadcastStarted
        ));
        emitToSession(session, "broadcast-status", mapOf(
                "started", room.broadcastStarted,
                "teacherSocketId", room.teacherSocketId == null ? "" : room.teacherSocketId
        ));

        if ("student".equals(role) && room.broadcastStarted && room.teacherSocketId != null && !room.teacherSocketId.isBlank()) {
            emitToSocketId(room.teacherSocketId, "student-joined", mapOf("socketId", session.getId()));
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onStudentJoined(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.isBlank()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        if (roomId == null || roomId.isBlank()) {
            return;
        }

        RoomState room = rooms.get(roomId);
        if (room == null || !room.broadcastStarted || room.teacherSocketId == null || room.teacherSocketId.isBlank()) {
            return;
        }
        if (!room.clients.containsKey(session.getId())) {
            return;
        }
        emitToSocketId(room.teacherSocketId, "student-joined", mapOf("socketId", session.getId()));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onStartBroadcast(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.isBlank()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        if (roomId == null || roomId.isBlank()) {
            return;
        }

        RoomState room = rooms.get(roomId);
        if (room == null || !session.getId().equals(room.teacherSocketId)) {
            return;
        }

        room.broadcastStarted = true;
        emitToRoom(roomId, "broadcast-status", mapOf(
                "started", true,
                "teacherSocketId", room.teacherSocketId
        ));

        for (ClientInfo client : room.clients.values()) {
            if ("student".equals(client.role)) {
                emitToSocketId(room.teacherSocketId, "student-joined", mapOf("socketId", client.socketId));
            }
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onStopBroadcast(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.isBlank()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        if (roomId == null || roomId.isBlank()) {
            return;
        }

        RoomState room = rooms.get(roomId);
        if (room == null || !session.getId().equals(room.teacherSocketId)) {
            return;
        }

        room.broadcastStarted = false;
        emitToRoom(roomId, "broadcast-status", mapOf(
                "started", false,
                "teacherSocketId", room.teacherSocketId == null ? "" : room.teacherSocketId
        ));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onWebrtcOffer(WebSocketSession session, JsonNode payload) {
        String toSocketId = trim(text(payload, "toSocketId"));
        JsonNode sdp = payload.path("sdp");
        if (toSocketId == null || toSocketId.isBlank() || sdp.isMissingNode() || sdp.isNull()) {
            return;
        }

        emitToSocketId(toSocketId, "webrtc-offer", mapOf(
                "fromSocketId", session.getId(),
                "sdp", objectMapper.convertValue(sdp, Object.class)
        ));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onWebrtcAnswer(WebSocketSession session, JsonNode payload) {
        String toSocketId = trim(text(payload, "toSocketId"));
        JsonNode sdp = payload.path("sdp");
        if (toSocketId == null || toSocketId.isBlank() || sdp.isMissingNode() || sdp.isNull()) {
            return;
        }

        emitToSocketId(toSocketId, "webrtc-answer", mapOf(
                "fromSocketId", session.getId(),
                "sdp", objectMapper.convertValue(sdp, Object.class)
        ));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onIceCandidate(WebSocketSession session, JsonNode payload) {
        String toSocketId = trim(text(payload, "toSocketId"));
        JsonNode candidate = payload.path("candidate");
        if (toSocketId == null || toSocketId.isBlank() || candidate.isMissingNode() || candidate.isNull()) {
            return;
        }

        emitToSocketId(toSocketId, "ice-candidate", mapOf(
                "fromSocketId", session.getId(),
                "candidate", objectMapper.convertValue(candidate, Object.class)
        ));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onChatMessage(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.isBlank()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        String msgText = trim(text(payload, "text"));
        String userName = trim(text(payload, "userName"));
        if (roomId == null || roomId.isBlank() || msgText == null || msgText.isBlank()) {
            return;
        }

        String id = trim(text(payload, "id"));
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        long at = payload.path("at").asLong(System.currentTimeMillis());

        emitToRoom(roomId, "chat-message", mapOf(
                "id", id,
                "userName", (userName == null || userName.isBlank()) ? "User" : userName,
                "text", msgText,
                "at", at
        ));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onPollUpdated(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.isBlank()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        JsonNode pollNode = payload.path("poll");
        if (roomId == null || roomId.isBlank() || pollNode.isMissingNode() || pollNode.isNull()) {
            return;
        }

        emitToRoom(roomId, "poll-updated", mapOf("poll", objectMapper.convertValue(pollNode, Object.class)));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, JsonNode payload
 * Output: void
 */
    private void onReaction(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.isBlank()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        String emoji = trim(text(payload, "emoji"));
        String userName = trim(text(payload, "userName"));
        if (roomId == null || roomId.isBlank() || emoji == null || emoji.isBlank()) {
            return;
        }
        long at = payload.path("at").asLong(System.currentTimeMillis());

        emitToRoom(roomId, "reaction", mapOf(
                "userName", (userName == null || userName.isBlank()) ? "User" : userName,
                "emoji", emoji,
                "at", at
        ));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: String roomId, RoomState room
 * Output: void
 */
    private void emitParticipants(String roomId, RoomState room) {
        List<Map<String, Object>> participants = new ArrayList<>();
        for (ClientInfo client : room.clients.values()) {
            participants.add(mapOf(
                    "socketId", client.socketId,
                    "userID", client.userId,
                    "userName", client.userName,
                    "host", room.teacherId != null && room.teacherId.equals(client.userId)
            ));
        }

        emitToRoom(roomId, "participants-update", mapOf(
                "participants", participants,
                "teacherSocketId", room.teacherSocketId == null ? "" : room.teacherSocketId
        ));
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: String roomId, String event, Map<String, Object> payload
 * Output: void
 */
    private void emitToRoom(String roomId, String event, Map<String, Object> payload) {
        RoomState room = rooms.get(roomId);
        if (room == null) {
            return;
        }
        for (String socketId : room.clients.keySet()) {
            emitToSocketId(socketId, event, payload);
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: String socketId, String event, Map<String, Object> payload
 * Output: void
 */
    private void emitToSocketId(String socketId, String event, Map<String, Object> payload) {
        WebSocketSession target = sessions.get(socketId);
        if (target == null || !target.isOpen()) {
            return;
        }
        emitToSession(target, event, payload);
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, String event, Map<String, Object> payload
 * Output: void
 */
    private void emitToSession(WebSocketSession session, String event, Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(mapOf("event", event, "payload", payload));
            sendRaw(session, new TextMessage(json));
        } catch (Exception ignored) {
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: WebSocketSession session, TextMessage payload
 * Output: void
 */
    private void sendRaw(WebSocketSession session, TextMessage payload) {
        if (!session.isOpen()) {
            return;
        }
        try {
            session.sendMessage(payload);
        } catch (IOException ignored) {
        }
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: JsonNode node, String field
 * Output: String
 */
    private static String text(JsonNode node, String field) {
        if (node == null || node.isMissingNode()) {
            return null;
        }
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) {
            return null;
        }
        return value.asText();
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: String value
 * Output: String
 */
    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: Object value
 * Output: String
 */
    private static String asText(Object value) {
        return value == null ? null : String.valueOf(value);
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: Object... kv
 * Output: Map<String, Object>
 */
    private static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            map.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return map;
    }

    private static final class RoomState {
        private volatile String teacherSocketId = "";
        private volatile String teacherId = "";
        private volatile boolean broadcastStarted;
/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: None
 * Output: Map<String, ClientInfo> clients = new ConcurrentHashMap<>();
 */
        private final Map<String, ClientInfo> clients = new ConcurrentHashMap<>();
    }

/**
 * Purpose: Handles realtime messaging for liveclass feature.
 * Inputs: String socketId, String userId, String userName, String role
 * Output: record
 */
    private record ClientInfo(String socketId, String userId, String userName, String role) {
    }
}

