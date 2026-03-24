/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains utility helpers for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.util;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class TimeUtil {

    private TimeUtil() {
    }

    // Purpose: Handles the nowUtc operation for this feature.
    // Inputs: None
    // Output: LocalDateTime
    public static LocalDateTime nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    // Purpose: Handles the nowLocal operation for this feature.
    // Inputs: None
    // Output: LocalDateTime
    public static LocalDateTime nowLocal() {
        return LocalDateTime.now();
    }
}
