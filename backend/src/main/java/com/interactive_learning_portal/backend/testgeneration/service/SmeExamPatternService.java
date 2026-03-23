package com.interactive_learning_portal.backend.testgeneration.service;

import com.interactive_learning_portal.backend.testgeneration.dto.SmeExamPatternResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.SmeExamSummaryDto;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeExamPattern;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeExamPatternSection;
import com.interactive_learning_portal.backend.testgeneration.repository.SmeExamPatternRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.SmeExamPatternSectionRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class SmeExamPatternService {

    private final JdbcTemplate jdbcTemplate;
    private final SmeExamPatternRepository patternRepository;
    private final SmeExamPatternSectionRepository sectionRepository;

    public SmeExamPatternService(JdbcTemplate jdbcTemplate,
                                 SmeExamPatternRepository patternRepository,
                                 SmeExamPatternSectionRepository sectionRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.patternRepository = patternRepository;
        this.sectionRepository = sectionRepository;
    }

    public List<SmeExamSummaryDto> listExamSummaries() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, name FROM exams ORDER BY name"
        );
        List<SmeExamSummaryDto> results = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String name = row.get("name") == null ? null : row.get("name").toString();
            SmeExamSummaryDto dto = new SmeExamSummaryDto();
            dto.setExamName(name);
            dto.setExamCode(toExamCode(name));
            results.add(dto);
        }
        return results;
    }

    public SmeExamPatternResponse getPatternByExamCode(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examCode is required");
        }
        SmeExamPattern pattern = patternRepository
                .findFirstByExamCodeIgnoreCaseAndActiveTrue(examCode.trim())
                .orElse(null);
        if (pattern != null) {
            List<SmeExamPatternSection> sections = sectionRepository.findByPatternId(pattern.getId());
            return toResponse(pattern, sections);
        }
        return buildFallbackPattern(examCode.trim());
    }

    public Long resolveExamIdByCodeStrict(String examCode) {
        Long examId = resolveExamIdByCodeLenient(examCode);
        if (examId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid examCode: " + examCode);
        }
        return examId;
    }

    public Long resolveExamIdByCodeLenient(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            return null;
        }
        String normalizedInput = normalizeExamToken(examCode);
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM exams WHERE UPPER(REPLACE(name, ' ', '_')) = UPPER(?) LIMIT 1",
                (rs, rowNum) -> rs.getLong("id"),
                examCode.trim()
        );
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT id, name FROM exams");
        for (Map<String, Object> row : rows) {
            String name = row.get("name") == null ? "" : row.get("name").toString();
            String normalized = normalizeExamToken(name);
            if (normalized.equals(normalizedInput)) {
                return ((Number) row.get("id")).longValue();
            }
        }
        return null;
    }

    private SmeExamPatternResponse buildFallbackPattern(String examCode) {
        Long examId = resolveExamIdByCodeStrict(examCode);
        String examName = jdbcTemplate.query(
                "SELECT name FROM exams WHERE id = ?",
                rs -> rs.next() ? rs.getString("name") : null,
                examId
        );
        Integer durationMinutes = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );

        List<Map<String, Object>> subjectRows = jdbcTemplate.queryForList(
                "SELECT id, name FROM subjects WHERE exam_id = ? ORDER BY id",
                examId
        );
        Map<Long, Integer> subjectCounts = new HashMap<>();
        List<Map<String, Object>> limitRows = jdbcTemplate.queryForList(
                "SELECT subject_id, max_questions FROM exam_subject_limits WHERE exam_id = ?",
                examId
        );
        for (Map<String, Object> row : limitRows) {
            Long subjectId = row.get("subject_id") == null ? null : ((Number) row.get("subject_id")).longValue();
            Integer maxQuestions = row.get("max_questions") == null ? null : ((Number) row.get("max_questions")).intValue();
            if (subjectId != null && maxQuestions != null && maxQuestions > 0) {
                subjectCounts.put(subjectId, maxQuestions);
            }
        }

        SmeExamPatternResponse response = new SmeExamPatternResponse();
        response.setExamCode(examCode);
        response.setExamName(examName);
        response.setVersion("DEFAULT");
        response.setDurationMinutes(durationMinutes);

        List<SmeExamPatternResponse.SubjectPattern> subjects = new ArrayList<>();
        for (Map<String, Object> row : subjectRows) {
            Long subjectId = row.get("id") == null ? null : ((Number) row.get("id")).longValue();
            String subjectName = row.get("name") == null ? null : row.get("name").toString();
            Integer count = subjectId == null ? null : subjectCounts.getOrDefault(subjectId, null);
            if (count == null) {
                continue;
            }
            SmeExamPatternResponse.SectionPattern section = new SmeExamPatternResponse.SectionPattern();
            section.setSectionName(null);
            section.setQuestionType("MCQ");
            section.setQuestionCount(count);
            section.setMarksPerQuestion(1);
            section.setNegativeMarks(0);

            SmeExamPatternResponse.SubjectPattern subject = new SmeExamPatternResponse.SubjectPattern();
            subject.setSubjectId(subjectId);
            subject.setSubjectName(subjectName);
            subject.setSections(List.of(section));
            subjects.add(subject);
        }
        response.setSubjects(subjects);
        return response;
    }

    private SmeExamPatternResponse toResponse(SmeExamPattern pattern, List<SmeExamPatternSection> sections) {
        SmeExamPatternResponse response = new SmeExamPatternResponse();
        response.setExamCode(pattern.getExamCode());
        response.setExamName(pattern.getExamName());
        response.setVersion(pattern.getVersion());
        response.setDurationMinutes(pattern.getDurationMinutes());

        Map<Long, String> subjectNames = resolveSubjectNames(
                sections.stream()
                        .map(SmeExamPatternSection::getSubjectId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList())
        );

        Map<Long, List<SmeExamPatternSection>> grouped = sections.stream()
                .filter(s -> s.getSubjectId() != null)
                .collect(Collectors.groupingBy(SmeExamPatternSection::getSubjectId));

        List<SmeExamPatternResponse.SubjectPattern> subjectPatterns = new ArrayList<>();
        for (Map.Entry<Long, List<SmeExamPatternSection>> entry : grouped.entrySet()) {
            Long subjectId = entry.getKey();
            String subjectName = subjectNames.get(subjectId);
            List<SmeExamPatternResponse.SectionPattern> sectionPatterns = entry.getValue().stream()
                    .sorted(Comparator.comparing(SmeExamPatternSection::getSectionName, Comparator.nullsFirst(String::compareToIgnoreCase)))
                    .map(section -> {
                        SmeExamPatternResponse.SectionPattern dto = new SmeExamPatternResponse.SectionPattern();
                        dto.setSectionName(section.getSectionName());
                        dto.setQuestionType(section.getQuestionType());
                        dto.setQuestionCount(section.getQuestionCount());
                        dto.setMarksPerQuestion(section.getMarksPerQuestion());
                        dto.setNegativeMarks(section.getNegativeMarks());
                        return dto;
                    })
                    .collect(Collectors.toList());

            SmeExamPatternResponse.SubjectPattern subject = new SmeExamPatternResponse.SubjectPattern();
            subject.setSubjectId(subjectId);
            subject.setSubjectName(subjectName);
            subject.setSections(sectionPatterns);
            subjectPatterns.add(subject);
        }
        response.setSubjects(subjectPatterns);
        return response;
    }

    private Map<Long, String> resolveSubjectNames(List<Long> subjectIds) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return Map.of();
        }
        String inClause = subjectIds.stream().map(id -> "?").collect(Collectors.joining(","));
        List<Object> params = new ArrayList<>(subjectIds);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, name FROM subjects WHERE id IN (" + inClause + ")",
                params.toArray()
        );
        Map<Long, String> names = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Long id = row.get("id") == null ? null : ((Number) row.get("id")).longValue();
            String name = row.get("name") == null ? null : row.get("name").toString();
            if (id != null) {
                names.put(id, name);
            }
        }
        return names;
    }

    private String normalizeExamToken(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    private String toExamCode(String name) {
        if (name == null) {
            return null;
        }
        String normalized = name.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
        return normalized.startsWith("_") ? normalized.substring(1) : normalized;
    }
}