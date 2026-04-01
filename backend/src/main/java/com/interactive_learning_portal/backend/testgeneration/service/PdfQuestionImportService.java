/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;

@Service
public class PdfQuestionImportService {

    private static final Pattern QUESTION_PATTERN = Pattern.compile(
            "^(?:Q(?:uestion)?\\s*\\d+[\\).:-]?|\\d+[\\).:-])\\s*(.+)$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern OPTION_TOKEN_PATTERN = Pattern.compile("([A-D])[\\).:-]\\s*", Pattern.CASE_INSENSITIVE);
    private static final Pattern ANSWER_PATTERN = Pattern.compile("^Answer\\s*[:\\-]\\s*([A-D1-4])$", Pattern.CASE_INSENSITIVE);
    private static final Pattern HINT_PATTERN = Pattern.compile("^Hint\\s*[:\\-]\\s*(.+)$", Pattern.CASE_INSENSITIVE);

    private final QuestionService questionService;

    public PdfQuestionImportService(QuestionService questionService) {
        this.questionService = questionService;
    }

    // Purpose: Handles the extractText operation for this feature.
    // Inputs: MultipartFile file
    // Output: String
    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PDF file is required");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are supported");
        }
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to read PDF", ex);
        }
    }

    // Purpose: Handles the parseQuestions operation for this feature.
    // Inputs: String rawText, Integer subjectId, Integer topicId, Integer chapterId, String difficulty, Integer marks, Long createdBy
    // Output: List<Question>
    public List<Question> parseQuestions(String rawText,
                                         Integer subjectId,
                                         Integer topicId,
                                         Integer chapterId,
                                         String difficulty,
                                         Integer marks,
                                         Long createdBy) {
        if (rawText == null || rawText.isBlank()) {
            return Collections.emptyList();
        }

        List<Question> questions = new ArrayList<>();
        Builder builder = null;

        String[] lines = rawText.split("\\R");
        for (String rawLine : lines) {
            String line = rawLine == null ? "" : rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            Matcher questionMatcher = QUESTION_PATTERN.matcher(line);
            if (questionMatcher.find()) {
                if (builder != null && builder.isValid()) {
                    questions.add(builder.build(subjectId, topicId, chapterId, difficulty, marks, createdBy));
                }
                builder = new Builder(normalizeLatexMarkup(questionMatcher.group(1).trim()));
                continue;
            }

            if (builder == null) {
                continue;
            }

            List<String> extractedOptions = extractOptionsFromLine(line);
            if (!extractedOptions.isEmpty()) {
                builder.options.addAll(extractedOptions);
                continue;
            }

            Matcher answerMatcher = ANSWER_PATTERN.matcher(line);
            if (answerMatcher.find()) {
                builder.answerKey = answerMatcher.group(1).toUpperCase();
                continue;
            }

            Matcher hintMatcher = HINT_PATTERN.matcher(line);
            if (hintMatcher.find()) {
                builder.hint = hintMatcher.group(1).trim();
                continue;
            }

            builder.questionText = builder.questionText + " " + normalizeLatexMarkup(line);
        }

        if (builder != null && builder.isValid()) {
            questions.add(builder.build(subjectId, topicId, chapterId, difficulty, marks, createdBy));
        }

        return questions;
    }

    // Purpose: Handles the importFromPdf operation for this feature.
    // Inputs: MultipartFile file, Integer subjectId, Integer topicId, Integer chapterId, String difficulty, Integer marks, Long createdBy, boolean persist
    // Output: List<Question>
    public List<Question> importFromPdf(MultipartFile file,
                                        Integer subjectId,
                                        Integer topicId,
                                        Integer chapterId,
                                        String difficulty,
                                        Integer marks,
                                        Long createdBy,
                                        boolean persist) {
        String rawText = extractText(file);
        List<Question> parsed = parseQuestions(rawText, subjectId, topicId, chapterId, difficulty, marks, createdBy);

        if (parsed.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No valid MCQ questions found. Expected format: Q1, A)/B)/C)/D), Answer: X"
            );
        }

        if (!persist) {
            return parsed;
        }

        return questionService.saveQuestions(parsed);
    }

    private static class Builder {
        private String questionText;
        private final List<String> options = new ArrayList<>();
        private String answerKey;
        private String hint;

        private Builder(String questionText) {
            this.questionText = questionText;
        }

    // Purpose: Handles the isValid operation for this feature.
    // Inputs: None
    // Output: boolean
        private boolean isValid() {
            return questionText != null && !questionText.isBlank() && options.size() >= 2;
        }

    // Purpose: Handles the build operation for this feature.
    // Inputs: Integer subjectId, Integer topicId, Integer chapterId, String difficulty, Integer marks, Long createdBy
    // Output: Question
        private Question build(Integer subjectId,
                               Integer topicId,
                               Integer chapterId,
                               String difficulty,
                               Integer marks,
                               Long createdBy) {
            Question q = new Question();
            q.setSubjectId(subjectId);
            q.setTopicId(topicId);
            q.setChapterId(chapterId);
            if (createdBy != null) {
                q.setCreatedBy(createdBy);
            }
            q.setDifficulty((difficulty == null || difficulty.isBlank()) ? "MEDIUM" : difficulty.toUpperCase());
            q.setQuestionType("MCQ");
            q.setStatus("ACTIVE");
            q.setMarks(marks == null || marks < 1 ? 1 : marks);
            q.setHint(hint);
            q.setQuestionText(normalizeLatexMarkup(questionText.trim()));

            int correctIndex = parseCorrectIndex(answerKey);
            List<QuestionOption> optionEntities = new ArrayList<>();

            for (int i = 0; i < options.size(); i++) {
                QuestionOption option = new QuestionOption();
                option.setOptionText(options.get(i));
                option.setCorrect(i == correctIndex);
                option.setQuestion(q);
                optionEntities.add(option);
            }

            if (correctIndex < 0 && !optionEntities.isEmpty()) {
                optionEntities.get(0).setCorrect(true);
            }

            q.setOptions(optionEntities);
            return q;
        }

    // Purpose: Handles the parseCorrectIndex operation for this feature.
    // Inputs: String key
    // Output: int
        private int parseCorrectIndex(String key) {
            if (key == null || key.isBlank()) {
                return -1;
            }
            String normalized = key.trim().toUpperCase();
            if (normalized.length() == 1 && normalized.charAt(0) >= 'A' && normalized.charAt(0) <= 'D') {
                return normalized.charAt(0) - 'A';
            }
            if (normalized.length() == 1 && normalized.charAt(0) >= '1' && normalized.charAt(0) <= '4') {
                return normalized.charAt(0) - '1';
            }
            return -1;
        }
    }

    // Purpose: Handles the extractOptionsFromLine operation for this feature.
    // Inputs: String line
    // Output: List<String>
    private List<String> extractOptionsFromLine(String line) {
        if (line == null || line.isBlank()) {
            return List.of();
        }
        Matcher matcher = OPTION_TOKEN_PATTERN.matcher(line);
        List<int[]> tokens = new ArrayList<>();
        while (matcher.find()) {
            tokens.add(new int[]{matcher.start(), matcher.end()});
        }
        if (tokens.isEmpty() || tokens.get(0)[0] != 0) {
            return List.of();
        }
        List<String> options = new ArrayList<>();
        for (int i = 0; i < tokens.size(); i++) {
            int textStart = tokens.get(i)[1];
            int textEnd = (i + 1 < tokens.size()) ? tokens.get(i + 1)[0] : line.length();
            String text = line.substring(textStart, textEnd).trim();
            if (!text.isBlank()) {
                options.add(normalizeLatexMarkup(text));
            }
        }
        return options;
    }

    // Purpose: Handles the normalizeLatexMarkup operation for this feature.
    // Inputs: String content
    // Output: String
    private static String normalizeLatexMarkup(String content) {
        if (content == null || content.isBlank()) {
            return content;
        }
        if (content.contains("$") || content.contains("\\(") || content.contains("\\[")) {
            return content;
        }
        return content.replaceAll(
                "(?<![$\\\\])((?:\\\\[a-zA-Z]+(?:\\{[^{}]*\\}){0,2})|(?:[A-Za-z0-9]+(?:\\s*)\\^[A-Za-z0-9]+)|(?:[A-Za-z0-9]+(?:\\s*)_[A-Za-z0-9]+))",
                "\\$$1\\$"
        );
    }
}
