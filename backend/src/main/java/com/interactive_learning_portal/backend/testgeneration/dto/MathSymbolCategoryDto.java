package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public record MathSymbolCategoryDto(String category, List<MathSymbolItemDto> symbols) {
}
