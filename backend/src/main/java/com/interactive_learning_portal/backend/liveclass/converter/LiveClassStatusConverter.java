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

        switch (status) {
            case UPCOMING:
                return "UPCOMING";
            case ONGOING:
                return "ONGOING";
            case COMPLETED:
                return "COMPLETED";
            case CANCELLED:
                return "CANCELLED";
            default:
                return "UPCOMING";
        }
    }

    @Override
    public LiveClassStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null) {
            return null;
        }

        String value = dbValue.trim().toUpperCase();
        switch (value) {
            case "SCHEDULED":
            case "UPCOMING":
                return LiveClassStatus.UPCOMING;
            case "LIVE":
            case "ONGOING":
                return LiveClassStatus.ONGOING;
            case "COMPLETED":
                return LiveClassStatus.COMPLETED;
            case "CANCELLED":
                return LiveClassStatus.CANCELLED;
            default:
                return LiveClassStatus.UPCOMING;
        }
    }
}

