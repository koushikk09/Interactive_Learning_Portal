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
 * Purpose: Handles to database column.
 * Inputs: LiveClassStatus status
 * Output: String
 */
    @Override
    public String convertToDatabaseColumn(LiveClassStatus status) {
        if (status == null) {
            return null;
        }
        if (status == LiveClassStatus.UPCOMING) {
            return "UPCOMING";
        }
        if (status == LiveClassStatus.ONGOING) {
            return "ONGOING";
        }
        if (status == LiveClassStatus.COMPLETED) {
            return "COMPLETED";
        }
        return "CANCELLED";
    }

/**
 * Purpose: Handles to entity attribute.
 * Inputs: String dbValue
 * Output: LiveClassStatus
 */
    @Override
    public LiveClassStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null) {
            return null;
        }

        String value = dbValue.trim().toUpperCase();
        if ("SCHEDULED".equals(value) || "UPCOMING".equals(value)) {
            return LiveClassStatus.UPCOMING;
        }
        if ("LIVE".equals(value) || "ONGOING".equals(value)) {
            return LiveClassStatus.ONGOING;
        }
        if ("COMPLETED".equals(value)) {
            return LiveClassStatus.COMPLETED;
        }
        if ("CANCELLED".equals(value)) {
            return LiveClassStatus.CANCELLED;
        }
        return LiveClassStatus.UPCOMING;
    }
}

