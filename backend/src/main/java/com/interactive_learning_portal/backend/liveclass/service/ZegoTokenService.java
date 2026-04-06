package com.interactive_learning_portal.backend.liveclass.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.interactive_learning_portal.backend.liveclass.properties.ZegoProperties;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Base64;

@Service
public class ZegoTokenService {

    private static final int DEFAULT_TTL_SECONDS = 3600;
    private static final int MAX_TTL_SECONDS = 24 * 24 * 3600;
    private static final int PRIVILEGE_LOGIN = 1;
    private static final int PRIVILEGE_PUBLISH = 2;
    private static final int PRIVILEGE_ENABLE = 1;
    private static final int PRIVILEGE_DISABLE = 0;

    private final ZegoProperties properties;
    private final ObjectMapper objectMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    public ZegoTokenService(ZegoProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public String generateRoomToken(String roomId, String userId, String role, Integer effectiveTimeInSeconds) {
        validateConfig();

        if (roomId == null || roomId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "roomId is required");
        }
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId is required");
        }

        int ttl = effectiveTimeInSeconds == null || effectiveTimeInSeconds <= 0
                ? DEFAULT_TTL_SECONDS
                : effectiveTimeInSeconds;
        if (ttl > MAX_TTL_SECONDS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token expiry cannot exceed 24 days");
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("room_id", roomId);
        Map<String, Integer> privilege = new LinkedHashMap<>();
        privilege.put(String.valueOf(PRIVILEGE_LOGIN), PRIVILEGE_ENABLE);
        privilege.put(String.valueOf(PRIVILEGE_PUBLISH), isPublisher(role) ? PRIVILEGE_ENABLE : PRIVILEGE_DISABLE);
        payload.put("privilege", privilege);
        payload.put("stream_id_list", null);

        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to build Zego payload", e);
        }

        try {
            long now = System.currentTimeMillis() / 1000L;
            long expire = now + ttl;
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("app_id", properties.getAppId());
            body.put("user_id", userId);
            body.put("nonce", secureRandom.nextInt(Integer.MAX_VALUE));
            body.put("ctime", now);
            body.put("expire", expire);
            body.put("payload", payloadJson);

            String iv = randomIv();
            byte[] cipherBytes = encryptBody(body, iv);

            byte[] tokenBytes = new byte[8 + 2 + 16 + 2 + cipherBytes.length];
            ByteBuffer header = ByteBuffer.wrap(tokenBytes).order(ByteOrder.BIG_ENDIAN);
            header.putInt(0);
            header.putInt((int) expire);

            byte[] ivBytes = iv.getBytes(StandardCharsets.UTF_8);
            if (ivBytes.length != 16) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal IV generation error");
            }

            header.putShort((short) ivBytes.length);
            header.put(ivBytes);
            header.putShort((short) cipherBytes.length);
            header.put(cipherBytes);

            return "04" + Base64.getEncoder().encodeToString(tokenBytes);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to generate Zego token", e);
        }
    }

    private byte[] encryptBody(Map<String, Object> body, String iv) throws Exception {
        byte[] keyBytes = properties.getServerSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "zego.server-secret must be 16, 24, or 32 bytes");
        }

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);

        return cipher.doFinal(objectMapper.writeValueAsString(body).getBytes(StandardCharsets.UTF_8));
    }

    private boolean isPublisher(String role) {
        return role != null && role.equalsIgnoreCase("teacher");
    }

    private void validateConfig() {
        if (properties.getAppId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "zego.app-id must be configured");
        }
        if (properties.getServerSecret() == null || properties.getServerSecret().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "zego.server-secret must be configured");
        }
    }

    private String randomIv() {
        final String alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder builder = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            builder.append(alphabet.charAt(secureRandom.nextInt(alphabet.length())));
        }
        return builder.toString();
    }
}

