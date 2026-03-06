package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public record LatexSnippetItemDto(String label, String snippet, String description, List<String> keywords) {
}
