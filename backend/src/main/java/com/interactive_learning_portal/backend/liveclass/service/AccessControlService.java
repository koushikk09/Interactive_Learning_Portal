/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
// Feature: Liveclass module component
public class AccessControlService {

// Section: Fields and dependencies

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: String role
 * Output: String
 */
    public String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role is required");
        }
        String normalized = role.trim().toLowerCase();
        if (!"teacher".equals(normalized) && !"student".equals(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        }
        return normalized;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long actorUserId
 * Output: long
 */
    public long requireActorUserId(Long actorUserId) {
        if (actorUserId == null || actorUserId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid X-User-Id header is required");
        }
        return actorUserId;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: long actorUserId, long requestedUserId, String subject
 * Output: void
 */
    public void requireSelf(long actorUserId, long requestedUserId, String subject) {
        if (actorUserId != requestedUserId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to request token for another " + subject);
        }
    }
}
