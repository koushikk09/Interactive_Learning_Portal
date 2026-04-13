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
public class LiveClassWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, RoomState> rooms = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public LiveClassWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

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
            case "start-broadcast" -> onStartBroadcast(session, payload);
            case "stop-broadcast" -> onStopBroadcast(session, payload);
            case "chat-message" -> onChatMessage(session, payload);
            case "poll-updated" -> onPollUpdated(session, payload);
            case "reaction" -> onReaction(session, payload);
            case "screen-share-started" -> onScreenShareEvent(session, payload, true);
            case "screen-share-stopped" -> onScreenShareEvent(session, payload, false);
            default -> {
                // ignore unknown events
            }
        }
    }

    public void broadcast(String message) {
        TextMessage payload = new TextMessage(message);
        sessions.entrySet().removeIf(entry -> !entry.getValue().isOpen());
        for (WebSocketSession session : sessions.values()) {
            sendRaw(session, payload);
        }
    }

    private void onJoinRoom(WebSocketSession session, JsonNode payload) {
        String roomId = normalizeId(text(payload, "roomId"));
        String userId = normalizeId(text(payload, "userId"));
        String userName = trim(text(payload, "userName"));
        String teacherId = normalizeId(text(payload, "teacherId"));
        String role = "teacher".equalsIgnoreCase(text(payload, "role")) ? "teacher" : "student";

        if (roomId == null || roomId.isBlank() || userId == null || userId.isBlank() || userName == null || userName.isBlank()) {
            emitToSession(session, "room-error", mapOf("message", "Invalid room join payload."));
            return;
        }

        RoomState room = rooms.computeIfAbsent(roomId, key -> new RoomState());
        if ("teacher".equals(role)) {
            String incomingTeacherId = (teacherId == null || teacherId.isBlank()) ? userId : teacherId;
            if (room.teacherSocketId != null && !room.teacherSocketId.isBlank() && !room.teacherSocketId.equals(session.getId())) {
                if (room.teacherId != null && !room.teacherId.isBlank() && !room.teacherId.equals(incomingTeacherId)) {
                    emitToSession(session, "room-error", mapOf("message", "A teacher is already connected to this class."));
                    return;
                }
                // Same teacher reconnecting: drop the old connection and allow takeover.
                WebSocketSession oldSession = sessions.get(room.teacherSocketId);
                if (oldSession != null && oldSession.isOpen()) {
                    try {
                        oldSession.close(CloseStatus.NORMAL);
                    } catch (IOException ignored) {
                    }
                }
                room.clients.remove(room.teacherSocketId);
            }
            room.teacherSocketId = session.getId();
            room.teacherId = incomingTeacherId;
            boolean broadcastStarted = payload.path("broadcastStarted").asBoolean(false);
            if (broadcastStarted) {
                room.broadcastStarted = true;
            }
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

    }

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
    }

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

    private void onScreenShareEvent(WebSocketSession session, JsonNode payload, boolean started) {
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
        emitToRoom(roomId, started ? "screen-share-started" : "screen-share-stopped", mapOf(
                "started", started
        ));
    }

    private void emitParticipants(String roomId, RoomState room) {
        List<Map<String, Object>> participants = new ArrayList<>();
        for (ClientInfo client : room.clients.values()) {
            boolean isHost = "teacher".equalsIgnoreCase(client.role)
                    || (room.teacherId != null && room.teacherId.equals(client.userId));
            participants.add(mapOf(
                    "socketId", client.socketId,
                    "userID", client.userId,
                    "userName", client.userName,
                    "host", isHost
            ));
        }

        emitToRoom(roomId, "participants-update", mapOf(
                "participants", participants,
                "teacherSocketId", room.teacherSocketId == null ? "" : room.teacherSocketId
        ));
    }

    private void emitToRoom(String roomId, String event, Map<String, Object> payload) {
        RoomState room = rooms.get(roomId);
        if (room == null) {
            return;
        }
        for (String socketId : room.clients.keySet()) {
            emitToSocketId(socketId, event, payload);
        }
    }

    private void emitToSocketId(String socketId, String event, Map<String, Object> payload) {
        WebSocketSession target = sessions.get(socketId);
        if (target == null || !target.isOpen()) {
            return;
        }
        emitToSession(target, event, payload);
    }

    private void emitToSession(WebSocketSession session, String event, Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(mapOf("event", event, "payload", payload));
            sendRaw(session, new TextMessage(json));
        } catch (Exception ignored) {
        }
    }

    private void sendRaw(WebSocketSession session, TextMessage payload) {
        if (!session.isOpen()) {
            return;
        }
        try {
            session.sendMessage(payload);
        } catch (IOException ignored) {
        }
    }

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

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static String normalizeId(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (trimmed.isBlank()) return null;
        String lower = trimmed.toLowerCase();
        if ("null".equals(lower) || "undefined".equals(lower) || "0".equals(lower)) {
            return null;
        }
        return trimmed;
    }

    private static String asText(Object value) {
        return value == null ? null : String.valueOf(value);
    }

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
        private final Map<String, ClientInfo> clients = new ConcurrentHashMap<>();
    }

    private record ClientInfo(String socketId, String userId, String userName, String role) {
    }
}

