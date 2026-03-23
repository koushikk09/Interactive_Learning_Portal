package com.interactive_learning_portal.backend.testgeneration.util;

import java.util.List;
import java.util.Locale;

public final class SmeQuestionTypeUtil {

    private SmeQuestionTypeUtil() {
    }

    public static String normalizeSmeType(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "MCQ" -> "MCQ";
            case "NAT", "NUMERICAL" -> "NAT";
            case "MULTI_CORRECT", "MSQ", "MULTIPLE_CORRECT" -> "MULTI_CORRECT";
            case "BOOLEAN" -> "MCQ";
            default -> normalized;
        };
    }

    public static List<String> toQuestionBankTypes(String smeType) {
        if (smeType == null) {
            return List.of();
        }
        String normalized = normalizeSmeType(smeType);
        return switch (normalized) {
            case "MCQ" -> List.of("MCQ", "BOOLEAN");
            case "NAT" -> List.of("NUMERICAL", "NAT");
            case "MULTI_CORRECT" -> List.of("MSQ", "MULTI_CORRECT");
            default -> List.of(normalized);
        };
    }
}