/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.enums.QuestionType;

@Service
public class PdfQuestionImportService {

    private static final Pattern QUESTION_PATTERN = Pattern.compile(
            "^(?:Q(?:uestion)?\\s*\\d+[\\).:-]?|\\d+[\\).:-])\\s*(.+)$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern OPTION_TOKEN_PATTERN = Pattern.compile(
            "([A-D])[\\).:-]\\s*",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern ANSWER_PATTERN = Pattern.compile(
            "^Answer\\s*[:\\-]\\s*(.+)$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern HINT_PATTERN = Pattern.compile(
            "^Hint\\s*[:\\-]\\s*(.+)$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern FIRST_NUMBER_PATTERN = Pattern.compile(
            "[-+]?\\d+(?:\\.\\d+)?"
    );

    private final QuestionService questionService;

    public PdfQuestionImportService(QuestionService questionService) {
        this.questionService = questionService;
    }

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PDF file is required");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are supported");
        }
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to read PDF", ex);
        }
    }

    public List<Question> parseQuestions(String rawText,
                                         Integer subjectId,
                                         Integer topicId,
                                         Integer chapterId,
                                         QuestionType questionType,
                                         String difficulty,
                                         Integer marks,
                                         Long createdBy) {
        if (rawText == null || rawText.isBlank()) {
            return Collections.emptyList();
        }

        QuestionType normalizedType = questionType == null ? QuestionType.MCQ : questionType;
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
                    questions.add(builder.build(subjectId, topicId, chapterId, normalizedType, difficulty, marks, createdBy));
                }
                builder = new Builder(normalizeLatexMarkup(questionMatcher.group(1).trim()), normalizedType);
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
                builder.answerKey = answerMatcher.group(1).trim();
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
            questions.add(builder.build(subjectId, topicId, chapterId, normalizedType, difficulty, marks, createdBy));
        }

        return questions;
    }

    public List<Question> importFromPdf(MultipartFile file,
                                        Integer subjectId,
                                        Integer topicId,
                                        Integer chapterId,
                                        QuestionType questionType,
                                        String difficulty,
                                        Integer marks,
                                        Long createdBy,
                                        boolean persist) {
        String rawText = extractText(file);
        List<Question> parsed = parseQuestions(rawText, subjectId, topicId, chapterId, questionType, difficulty, marks, createdBy);

        if (parsed.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No valid questions found for the selected question type"
            );
        }

        if (!persist) {
            return parsed;
        }

        return questionService.saveQuestions(parsed);
    }

    private static class Builder {
        private final QuestionType questionType;
        private String questionText;
        private final List<String> options = new ArrayList<>();
        private String answerKey;
        private String hint;

        private Builder(String questionText, QuestionType questionType) {
            this.questionText = questionText;
            this.questionType = questionType == null ? QuestionType.MCQ : questionType;
        }

        private boolean isValid() {
            if (questionText == null || questionText.isBlank()) {
                return false;
            }

            return switch (questionType) {
                case MCQ, MSQ, BOOLEAN -> options.size() >= 2 || questionType == QuestionType.BOOLEAN;
                case NUMERICAL, SUBJECTIVE -> true;
            };
        }

        private Question build(Integer subjectId,
                               Integer topicId,
                               Integer chapterId,
                               QuestionType questionType,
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
            q.setDifficulty((difficulty == null || difficulty.isBlank()) ? "MEDIUM" : difficulty.toUpperCase(Locale.ROOT));
            q.setQuestionType(questionType == null ? QuestionType.MCQ.name() : questionType.name());
            q.setStatus("ACTIVE");
            q.setMarks(marks == null || marks < 1 ? 1 : marks);
            q.setHint(hint);
            q.setQuestionText(normalizeLatexMarkup(questionText.trim()));

            switch (questionType) {
                case MCQ -> buildMcqOptions(q, false);
                case MSQ -> buildMcqOptions(q, true);
                case BOOLEAN -> buildBooleanOptions(q);
                case NUMERICAL -> buildNumericalAnswer(q);
                case SUBJECTIVE -> q.setOptions(Collections.emptyList());
            }

            return q;
        }

        private void buildMcqOptions(Question q, boolean allowMultipleCorrect) {
            List<QuestionOption> optionEntities = new ArrayList<>();
            List<Integer> correctIndexes = parseCorrectIndexes(answerKey);

            for (int i = 0; i < options.size(); i++) {
                QuestionOption option = new QuestionOption();
                option.setOptionText(options.get(i));
                option.setCorrect(correctIndexes.contains(i));
                option.setQuestion(q);
                optionEntities.add(option);
            }

            if (optionEntities.isEmpty()) {
                q.setOptions(Collections.emptyList());
                return;
            }

            if (correctIndexes.isEmpty()) {
                optionEntities.get(0).setCorrect(true);
            } else if (!allowMultipleCorrect && correctIndexes.size() > 1) {
                for (int i = 0; i < optionEntities.size(); i++) {
                    optionEntities.get(i).setCorrect(i == correctIndexes.get(0));
                }
            }

            q.setOptions(optionEntities);
        }

        private void buildBooleanOptions(Question q) {
            boolean correctTrue = parseBooleanAnswer(answerKey);
            List<QuestionOption> optionEntities = new ArrayList<>();

            QuestionOption trueOption = new QuestionOption();
            trueOption.setOptionText("True");
            trueOption.setCorrect(correctTrue);
            trueOption.setQuestion(q);
            optionEntities.add(trueOption);

            QuestionOption falseOption = new QuestionOption();
            falseOption.setOptionText("False");
            falseOption.setCorrect(!correctTrue);
            falseOption.setQuestion(q);
            optionEntities.add(falseOption);

            q.setOptions(optionEntities);
        }

        private void buildNumericalAnswer(Question q) {
            Double answer = parseFirstNumber(answerKey);
            if (answer != null) {
                q.setNumericalMin(answer);
                q.setNumericalMax(answer);
            }
            q.setOptions(Collections.emptyList());
        }

        private List<Integer> parseCorrectIndexes(String key) {
            if (key == null || key.isBlank()) {
                return List.of();
            }

            String normalized = key.trim().toUpperCase(Locale.ROOT);
            List<Integer> indexes = new ArrayList<>();

            for (char ch : normalized.toCharArray()) {
                if (ch >= 'A' && ch <= 'D') {
                    int index = ch - 'A';
                    if (!indexes.contains(index)) {
                        indexes.add(index);
                    }
                } else if (ch >= '1' && ch <= '4') {
                    int index = ch - '1';
                    if (!indexes.contains(index)) {
                        indexes.add(index);
                    }
                }
            }

            return indexes;
        }

        private boolean parseBooleanAnswer(String key) {
            if (key == null || key.isBlank()) {
                return true;
            }

            String normalized = key.trim().toUpperCase(Locale.ROOT);
            return normalized.startsWith("T")
                    || normalized.startsWith("1")
                    || normalized.contains("TRUE")
                    || normalized.contains("YES");
        }

        private Double parseFirstNumber(String key) {
            if (key == null || key.isBlank()) {
                return null;
            }

            Matcher matcher = FIRST_NUMBER_PATTERN.matcher(key);
            if (!matcher.find()) {
                return null;
            }

            try {
                return Double.valueOf(matcher.group());
            } catch (NumberFormatException ex) {
                return null;
            }
        }
    }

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
