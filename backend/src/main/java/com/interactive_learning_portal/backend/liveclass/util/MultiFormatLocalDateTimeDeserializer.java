/**
 * Author: B Tejaswini
 * Description: Utility helpers for liveclass module.
 */

package com.interactive_learning_portal.backend.liveclass.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

// Feature: Liveclass module component
public class MultiFormatLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

// Section: Fields and dependencies

/**
 * Purpose: Performs utility operation for liveclass feature.
 * Inputs: DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"), DateTimeFormatter.ofPattern("dd-MM-yyyy'T'HH:mm:ss"), DateTimeFormatter.ofPattern("dd-MM-yyyy'T'HH:mm"), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"), DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
 * Output: List<DateTimeFormatter> SUPPORTED_PATTERNS = List.of( DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"), DateTimeFormatter.ofPattern("dd-MM-yyyy'T'HH:mm:ss"), DateTimeFormatter.ofPattern("dd-MM-yyyy'T'HH:mm"), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"), DateTimeFormatter.
 */
    private static final List<DateTimeFormatter> SUPPORTED_PATTERNS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy'T'HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy'T'HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
    );

/**
 * Purpose: Performs utility operation for liveclass feature.
 * Inputs: JsonParser parser, DeserializationContext context
 * Output: LocalDateTime
 */
    @Override
    public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String raw = parser.getValueAsString();
        if (raw == null || raw.isBlank()) {
            return null;
        }

        String value = raw.trim();
        try {
            return OffsetDateTime.parse(value).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
            // Try known local formats below.
        }

        for (DateTimeFormatter formatter : SUPPORTED_PATTERNS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
                // Continue trying known formats.
            }
        }

        throw InvalidFormatException.from(
                parser,
                "Invalid date-time format. Use yyyy-MM-dd'T'HH:mm[:ss]",
                value,
                LocalDateTime.class
        );
    }
}

