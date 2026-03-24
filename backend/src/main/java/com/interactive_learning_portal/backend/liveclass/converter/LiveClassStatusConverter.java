/**
 * Author: B Tejaswini
 * Description: JPA converter for liveclass types.
 */

package com.interactive_learning_portal.backend.liveclass.converter;

import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
// Feature: Liveclass module component
public class LiveClassStatusConverter implements AttributeConverter<LiveClassStatus, String> {

// Section: Fields and dependencies

/**
 * Purpose: Converts between liveclass enum and database value.
 * Inputs: LiveClassStatus status
 * Output: String
 */
    @Override
    public String convertToDatabaseColumn(LiveClassStatus status) {
        if (status == null) {
            return null;
        }

        return switch (status) {
            case UPCOMING -> "UPCOMING";
            case ONGOING -> "ONGOING";
            case COMPLETED -> "COMPLETED";
            case CANCELLED -> "CANCELLED";
        };
    }

/**
 * Purpose: Converts between liveclass enum and database value.
 * Inputs: String dbValue
 * Output: LiveClassStatus
 */
    @Override
    public LiveClassStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null) {
            return null;
        }

        String value = dbValue.trim().toUpperCase();
        return switch (value) {
            case "SCHEDULED", "UPCOMING" -> LiveClassStatus.UPCOMING;
            case "LIVE", "ONGOING" -> LiveClassStatus.ONGOING;
            case "COMPLETED" -> LiveClassStatus.COMPLETED;
            case "CANCELLED" -> LiveClassStatus.CANCELLED;
            default -> LiveClassStatus.UPCOMING;
        };
    }
}

