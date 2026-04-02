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
        if (roomId == null || roomId.trim().isEmpty()) {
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
        if (event == null || event.trim().isEmpty()) {
            return;
        }

        switch (event) {
            case "join-room":
                onJoinRoom(session, payload);
                break;
            case "student-joined":
                onStudentJoined(session, payload);
                break;
            case "start-broadcast":
                onStartBroadcast(session, payload);
                break;
            case "stop-broadcast":
                onStopBroadcast(session, payload);
                break;
            case "webrtc-offer":
                onWebrtcOffer(session, payload);
                break;
            case "webrtc-answer":
                onWebrtcAnswer(session, payload);
                break;
            case "ice-candidate":
                onIceCandidate(session, payload);
                break;
            case "chat-message":
                onChatMessage(session, payload);
                break;
            case "poll-updated":
                onPollUpdated(session, payload);
                break;
            case "reaction":
                onReaction(session, payload);
                break;
            default:
                // ignore unknown events
                break;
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
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.trim().isEmpty()) {
            roomId = "class-" + session.getId();
        }

        String userId = trim(text(payload, "userId"));
        if (userId == null || userId.trim().isEmpty()) {
            userId = "guest-" + session.getId();
        }

        String userName = trim(text(payload, "userName"));
        if (userName == null || userName.trim().isEmpty()) {
            userName = "User";
        }

        String teacherId = trim(text(payload, "teacherId"));
        String role = "teacher".equalsIgnoreCase(text(payload, "role")) ? "teacher" : "student";

        RoomState room = rooms.computeIfAbsent(roomId, key -> new RoomState());
        if ("teacher".equals(role)) {
            if (room.teacherSocketId != null && !room.teacherSocketId.trim().isEmpty() && !room.teacherSocketId.equals(session.getId())) {
                emitToSession(session, "room-error", mapOf("message", "A teacher is already connected to this class."));
                return;
            }
            room.teacherSocketId = session.getId();
            room.teacherId = (teacherId == null || teacherId.trim().isEmpty()) ? userId : teacherId;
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

        if ("student".equals(role) && room.broadcastStarted && room.teacherSocketId != null && !room.teacherSocketId.trim().isEmpty()) {
            emitToSocketId(room.teacherSocketId, "student-joined", mapOf("socketId", session.getId()));
        }
    }

    private void onStudentJoined(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.trim().isEmpty()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        if (roomId == null || roomId.trim().isEmpty()) {
            return;
        }

        RoomState room = rooms.get(roomId);
        if (room == null || !room.broadcastStarted || room.teacherSocketId == null || room.teacherSocketId.trim().isEmpty()) {
            return;
        }
        if (!room.clients.containsKey(session.getId())) {
            return;
        }
        emitToSocketId(room.teacherSocketId, "student-joined", mapOf("socketId", session.getId()));
    }

    private void onStartBroadcast(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.trim().isEmpty()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        if (roomId == null || roomId.trim().isEmpty()) {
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

    private void onStopBroadcast(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.trim().isEmpty()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        if (roomId == null || roomId.trim().isEmpty()) {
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

    private void onWebrtcOffer(WebSocketSession session, JsonNode payload) {
        String toSocketId = trim(text(payload, "toSocketId"));
        JsonNode sdp = payload.path("sdp");
        if (toSocketId == null || toSocketId.trim().isEmpty() || sdp.isMissingNode() || sdp.isNull()) {
            return;
        }

        emitToSocketId(toSocketId, "webrtc-offer", mapOf(
                "fromSocketId", session.getId(),
                "sdp", objectMapper.convertValue(sdp, Object.class)
        ));
    }

    private void onWebrtcAnswer(WebSocketSession session, JsonNode payload) {
        String toSocketId = trim(text(payload, "toSocketId"));
        JsonNode sdp = payload.path("sdp");
        if (toSocketId == null || toSocketId.trim().isEmpty() || sdp.isMissingNode() || sdp.isNull()) {
            return;
        }

        emitToSocketId(toSocketId, "webrtc-answer", mapOf(
                "fromSocketId", session.getId(),
                "sdp", objectMapper.convertValue(sdp, Object.class)
        ));
    }

    private void onIceCandidate(WebSocketSession session, JsonNode payload) {
        String toSocketId = trim(text(payload, "toSocketId"));
        JsonNode candidate = payload.path("candidate");
        if (toSocketId == null || toSocketId.trim().isEmpty() || candidate.isMissingNode() || candidate.isNull()) {
            return;
        }

        emitToSocketId(toSocketId, "ice-candidate", mapOf(
                "fromSocketId", session.getId(),
                "candidate", objectMapper.convertValue(candidate, Object.class)
        ));
    }

    private void onChatMessage(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.trim().isEmpty()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        String msgText = trim(text(payload, "text"));
        String userName = trim(text(payload, "userName"));
        if (roomId == null || roomId.trim().isEmpty() || msgText == null || msgText.trim().isEmpty()) {
            return;
        }

        String id = trim(text(payload, "id"));
        if (id == null || id.trim().isEmpty()) {
            id = UUID.randomUUID().toString();
        }
        long at = payload.path("at").asLong(System.currentTimeMillis());

        emitToRoom(roomId, "chat-message", mapOf(
                "id", id,
                "userName", (userName == null || userName.trim().isEmpty()) ? "User" : userName,
                "text", msgText,
                "at", at
        ));
    }

    private void onPollUpdated(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.trim().isEmpty()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        JsonNode pollNode = payload.path("poll");
        if (roomId == null || roomId.trim().isEmpty() || pollNode.isMissingNode() || pollNode.isNull()) {
            return;
        }

        emitToRoom(roomId, "poll-updated", mapOf("poll", objectMapper.convertValue(pollNode, Object.class)));
    }

    private void onReaction(WebSocketSession session, JsonNode payload) {
        String roomId = trim(text(payload, "roomId"));
        if (roomId == null || roomId.trim().isEmpty()) {
            roomId = asText(session.getAttributes().get("roomId"));
        }
        String emoji = trim(text(payload, "emoji"));
        String userName = trim(text(payload, "userName"));
        if (roomId == null || roomId.trim().isEmpty() || emoji == null || emoji.trim().isEmpty()) {
            return;
        }
        long at = payload.path("at").asLong(System.currentTimeMillis());

        emitToRoom(roomId, "reaction", mapOf(
                "userName", (userName == null || userName.trim().isEmpty()) ? "User" : userName,
                "emoji", emoji,
                "at", at
        ));
    }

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

    private static final class ClientInfo {
        private final String socketId;
        private final String userId;
        private final String userName;
        private final String role;

        private ClientInfo(String socketId, String userId, String userName, String role) {
            this.socketId = socketId;
            this.userId = userId;
            this.userName = userName;
            this.role = role;
        }
    }
}


