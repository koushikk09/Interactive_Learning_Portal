/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;

public class PdfImportResponse {

    private int extractedCount;
    private int savedCount;
    private String extractedText;
    private List<Question> questions;

    public int getExtractedCount() {
        return extractedCount;
    }

    public void setExtractedCount(int extractedCount) {
        this.extractedCount = extractedCount;
    }

    public int getSavedCount() {
        return savedCount;
    }

    public void setSavedCount(int savedCount) {
        this.savedCount = savedCount;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }
}
