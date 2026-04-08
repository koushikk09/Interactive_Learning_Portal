package com.interactive_learning_portal.backend.liveclass.converter;

import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class LiveClassStatusConverter implements AttributeConverter<LiveClassStatus, String> {

    @Override
    public String convertToDatabaseColumn(LiveClassStatus status) {
        if (status == null) {
            return null;
        }

        return switch (status) {
            case SCHEDULED -> "UPCOMING";
            case UPCOMING -> "UPCOMING";
            case ONGOING -> "ONGOING";
            case COMPLETED -> "COMPLETED";
            case CANCELLED -> "CANCELLED";
        };
    }

    @Override
    public LiveClassStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null) {
            return null;
        }

        String value = dbValue.trim().toUpperCase();
        return switch (value) {
            case "SCHEDULED" -> LiveClassStatus.UPCOMING;
            case "UPCOMING" -> LiveClassStatus.UPCOMING;
            case "ONGOING", "LIVE" -> LiveClassStatus.ONGOING;
            case "COMPLETED" -> LiveClassStatus.COMPLETED;
            case "CANCELLED" -> LiveClassStatus.CANCELLED;
            default -> LiveClassStatus.UPCOMING;
        };
    }
}

