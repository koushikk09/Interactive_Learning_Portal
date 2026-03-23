package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeSuggestResponse {
    private List<SmeSuggestSectionResponse> sections;

    public List<SmeSuggestSectionResponse> getSections() { return sections; }
    public void setSections(List<SmeSuggestSectionResponse> sections) { this.sections = sections; }
}