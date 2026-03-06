package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public record LatexSnippetCategoryDto(String category, List<LatexSnippetItemDto> snippets) {
}
