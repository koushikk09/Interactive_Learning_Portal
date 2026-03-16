package com.interactive_learning_portal.backend.testgeneration.util;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class TimeUtil {

    private TimeUtil() {
    }

    public static LocalDateTime nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    public static LocalDateTime nowLocal() {
        return LocalDateTime.now();
    }
}
