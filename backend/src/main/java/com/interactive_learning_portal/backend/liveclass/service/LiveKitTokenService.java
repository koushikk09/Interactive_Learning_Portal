/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
// Feature: Liveclass module component
public class LiveKitTokenService {

// Section: Fields and dependencies
    private final LiveClassRepository liveClassRepository;
    private final AccessControlService accessControl;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveClassRepository liveClassRepository, AccessControlService accessControl
 * Output: Instance of class
 */
    public LiveKitTokenService(LiveClassRepository liveClassRepository, AccessControlService accessControl) {
        this.liveClassRepository = liveClassRepository;
        this.accessControl = accessControl;
    }

    @Value("${livekit.url}")
    private String liveKitUrl;

    @Value("${livekit.api-key}")
    private String apiKey;

    @Value("${livekit.api-secret}")
    private String apiSecret;

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: None
 * Output: String
 */
    public String getLiveKitUrl() {
        return liveKitUrl;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: None
 * Output: Map<String, Object>
 */
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", liveKitUrl);

        URI uri;
        try {
            uri = URI.create(liveKitUrl);
        } catch (Exception ex) {
            result.put("reachable", false);
            result.put("message", "Invalid livekit.url");
            return result;
        }

        String host = uri.getHost();
        int port = uri.getPort();
        if (host == null || host.isBlank()) {
            result.put("reachable", false);
            result.put("message", "livekit.url host is missing");
            return result;
        }
        if (port < 1) {
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
            port = "wss".equals(scheme) ? 443 : 7880;
        }

        result.put("host", host);
        result.put("port", port);
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            result.put("reachable", true);
            result.put("message", "LiveKit TCP port reachable");
        } catch (Exception ex) {
            result.put("reachable", false);
            result.put("message", "LiveKit server not reachable");
        }
        return result;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long classId, String roomId, String userId, String userName, String role, Long actorUserId, String actorRole
 * Output: String
 */
    public String issueToken(Long classId,
                             String roomId,
                             String userId,
                             String userName,
                             String role,
                             Long actorUserId,
                             String actorRole) {
        String normalizedRole = accessControl.normalizeRole(role);

        LiveClass liveClass = liveClassRepository.findById(classId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Live class not found"));
        if (liveClass.getMeetingLink() != null
                && !liveClass.getMeetingLink().isBlank()
                && !liveClass.getMeetingLink().equals(roomId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid room for class");
        }

        if (actorUserId != null || (actorRole != null && !actorRole.isBlank())) {
            long actorId = accessControl.requireActorUserId(actorUserId);
            String normalizedActorRole = accessControl.normalizeRole(actorRole);

            if (!normalizedRole.equals(normalizedActorRole)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Actor role does not match requested token role");
            }

            Long requestedUserId = parseUserId(userId);
            if (requestedUserId == null || requestedUserId <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid userId is required");
            }
            accessControl.requireSelf(actorId, requestedUserId, "user");
        }

        String sanitizedRole = "teacher".equals(normalizedRole) ? "teacher" : "student";
        String identityPrefix = "teacher".equals(sanitizedRole) ? "teacher-" : "student-";
        String identity = identityPrefix + sanitizeUserId(userId);
        boolean canPublish = "teacher".equals(sanitizedRole);

        long now = Instant.now().getEpochSecond();
        long exp = now + (60 * 60 * 24); // 24 hours

        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = "{"
                + "\"iss\":\"" + escapeJson(apiKey) + "\","
                + "\"nbf\":" + (now - 5) + ","
                + "\"exp\":" + exp + ","
                + "\"sub\":\"" + escapeJson(identity) + "\","
                + "\"name\":\"" + escapeJson(userName == null || userName.isBlank() ? identity : userName) + "\","
                + "\"video\":{"
                + "\"room\":\"" + escapeJson(roomId) + "\","
                + "\"roomJoin\":true,"
                + "\"canPublish\":" + canPublish + ","
                + "\"canSubscribe\":true,"
                + "\"canPublishData\":true"
                + "}"
                + "}";

        String encodedHeader = base64Url(header.getBytes(StandardCharsets.UTF_8));
        String encodedPayload = base64Url(payload.getBytes(StandardCharsets.UTF_8));
        String unsigned = encodedHeader + "." + encodedPayload;
        String signature = hmacSha256(unsigned, apiSecret);
        return unsigned + "." + signature;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: String userId, String role
 * Output: String
 */
    public String buildIdentity(String userId, String role) {
        String identityPrefix = "teacher".equalsIgnoreCase(role) ? "teacher-" : "student-";
        return identityPrefix + sanitizeUserId(userId);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: String userId
 * Output: Long
 */
    private static Long parseUserId(String userId) {
        if (userId == null) {
            return null;
        }
        try {
            return Long.parseLong(userId.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: String userId
 * Output: String
 */
    private static String sanitizeUserId(String userId) {
        String value = userId == null ? "" : userId.trim();
        if (value.isBlank()) {
            value = String.valueOf(Instant.now().toEpochMilli());
        }
        return value.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: String data, String secret
 * Output: String
 */
    private static String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return base64Url(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate LiveKit token", ex);
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: byte[] value
 * Output: String
 */
    private static String base64Url(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: String value
 * Output: String
 */
    private static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}
