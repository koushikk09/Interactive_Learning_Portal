/**
 * Author: B Tejaswini
 * Description: Utility helpers for liveclass module.
 */

package com.interactive_learning_portal.backend.liveclass.util;

import java.security.SecureRandom;

// Feature: Liveclass module component
public final class RoomIdGenerator {

// Section: Fields and dependencies

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int DEFAULT_LENGTH = 10;
/**
 * Purpose: Performs utility operation for liveclass feature.
 * Inputs: None
 * Output: SecureRandom RANDOM = new
 */
    private static final SecureRandom RANDOM = new SecureRandom();

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: None
 * Output: Instance of class
 */
    private RoomIdGenerator() {
    }

/**
 * Purpose: Performs utility operation for liveclass feature.
 * Inputs: None
 * Output: String
 */
    public static String generate() {
        return generate(DEFAULT_LENGTH);
    }

/**
 * Purpose: Performs utility operation for liveclass feature.
 * Inputs: int length
 * Output: String
 */
    public static String generate(int length) {
        if (length < 6) {
            throw new IllegalArgumentException("Room ID length must be at least 6");
        }

        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return builder.toString();
    }
}

