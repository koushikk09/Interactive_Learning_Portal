/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines constant values used by the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum QuestionType {
    MCQ,
    MSQ,
    NUMERICAL,
    SUBJECTIVE,
    BOOLEAN

    ;

    @JsonCreator
    public static QuestionType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (QuestionType type : QuestionType.values()) {
            if (type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid questionType: " + value);
    }
}
