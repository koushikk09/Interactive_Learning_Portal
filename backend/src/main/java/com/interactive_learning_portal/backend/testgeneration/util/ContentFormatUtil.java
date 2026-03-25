/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains utility helpers for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.util;

import com.interactive_learning_portal.backend.testgeneration.enums.ContentFormat;

public final class ContentFormatUtil {

    private ContentFormatUtil() {
    }

    // Purpose: Handles the resolve operation for this feature.
    // Inputs: ContentFormat requested, String text
    // Output: ContentFormat
    public static ContentFormat resolve(ContentFormat requested, String text) {
        if (requested != null) {
            return requested;
        }
        return infer(text);
    }

    // Purpose: Handles the infer operation for this feature.
    // Inputs: String text
    // Output: ContentFormat
    public static ContentFormat infer(String text) {
        if (text == null || text.isBlank()) {
            return ContentFormat.PLAIN;
        }
        boolean hasInline = text.contains("\\(") && text.contains("\\)");
        boolean hasBlock = text.contains("$$");
        boolean hasLatexCmd = text.matches(".*\\\\[a-zA-Z]+.*");

        if (hasInline || hasBlock || hasLatexCmd) {
            return ContentFormat.MIXED;
        }
        return ContentFormat.PLAIN;
    }
}
