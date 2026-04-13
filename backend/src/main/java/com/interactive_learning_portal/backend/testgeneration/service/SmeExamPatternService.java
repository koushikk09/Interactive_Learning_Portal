/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import com.interactive_learning_portal.backend.testgeneration.dto.SmeExamPatternResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.SmeExamPatternUpsertRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SmeExamSummaryDto;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeExamPattern;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeExamPatternSection;
import com.interactive_learning_portal.backend.testgeneration.repository.SmeExamPatternRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.SmeExamPatternSectionRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class SmeExamPatternService {

    private final JdbcTemplate jdbcTemplate;
    private final SmeExamPatternRepository patternRepository;
    private final SmeExamPatternSectionRepository sectionRepository;
    private volatile List<SmeExamSummaryDto> examSummariesCache;
    private final ConcurrentMap<String, SmeExamPatternResponse> patternCache = new ConcurrentHashMap<>();

    public SmeExamPatternService(JdbcTemplate jdbcTemplate,
                                 SmeExamPatternRepository patternRepository,
                                 SmeExamPatternSectionRepository sectionRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.patternRepository = patternRepository;
        this.sectionRepository = sectionRepository;
    }

    // Purpose: Handles the listExamSummaries operation for this feature.
    // Inputs: None
    // Output: List<SmeExamSummaryDto>
    public List<SmeExamSummaryDto> listExamSummaries() {
        List<SmeExamSummaryDto> cached = examSummariesCache;
        if (cached != null) {
            return cached;
        }
        Map<String, SmeExamSummaryDto> results = new LinkedHashMap<>();
        for (String examName : supportedExamNames()) {
            SmeExamSummaryDto dto = new SmeExamSummaryDto();
            dto.setExamName(examName);
            dto.setExamCode(canonicalExamCode(examName));
            results.put(dto.getExamCode(), dto);
        }

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, name FROM exams ORDER BY name"
            );
            for (Map<String, Object> row : rows) {
                String name = row.get("name") == null ? null : row.get("name").toString();
                if (name == null || isHiddenLegacyExam(name)) {
                    continue;
                }
                SmeExamSummaryDto dto = new SmeExamSummaryDto();
                dto.setExamName(name);
                dto.setExamCode(canonicalExamCode(name));
                results.putIfAbsent(dto.getExamCode(), dto);
            }
        } catch (Exception ignored) {
            // Older environments may not have the legacy exams table; fixed SME exams still work.
        }
        List<SmeExamSummaryDto> summaries = new ArrayList<>(results.values());
        examSummariesCache = List.copyOf(summaries);
        return summaries;
    }

    // Purpose: Handles the getPatternByExamCode operation for this feature.
    // Inputs: String examCode
    // Output: SmeExamPatternResponse
    public SmeExamPatternResponse getPatternByExamCode(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examCode is required");
        }
        String cacheKey = normalizeExamToken(examCode.trim());
        SmeExamPatternResponse cached = patternCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        SmeExamPattern pattern;
        try {
            pattern = patternRepository
                    .findFirstByExamCodeIgnoreCaseAndActiveTrue(examCode.trim())
                    .orElse(null);
        } catch (Exception ex) {
            // If SME tables are not yet created, fall back to legacy exam pattern tables.
            pattern = null;
        }
        if (pattern != null) {
            List<SmeExamPatternSection> sections = sectionRepository.findByPatternId(pattern.getId());
            SmeExamPatternResponse response = toResponse(pattern, sections, Map.of());
            patternCache.putIfAbsent(cacheKey, response);
            return response;
        }
        SmeExamPatternResponse fixedPattern = buildFixedPattern(examCode.trim());
        if (fixedPattern != null) {
            patternCache.putIfAbsent(cacheKey, fixedPattern);
            return fixedPattern;
        }
        SmeExamPatternResponse response = buildFallbackPattern(examCode.trim());
        patternCache.putIfAbsent(cacheKey, response);
        return response;
    }

    @Transactional
    public SmeExamPatternResponse savePattern(String examCode, SmeExamPatternUpsertRequest request) {
        if (examCode == null || examCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examCode is required");
        }
        if (request == null || request.getSubjects() == null || request.getSubjects().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjects are required");
        }

        Long examId = resolveExamIdByCodeLenient(examCode);
        if (examId == null && resolveFixedPatternSpec(examCode) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid examCode: " + examCode);
        }
        SmeExamPattern pattern = patternRepository
                .findFirstByExamCodeIgnoreCaseAndActiveTrue(examCode.trim())
                .orElseGet(SmeExamPattern::new);

        pattern.setExamId(examId);
        pattern.setExamCode(examCode.trim().toUpperCase(Locale.ROOT));
        pattern.setExamName(resolvePatternExamName(examId, request.getExamName(), examCode));
        pattern.setVersion(resolvePatternVersion(pattern, request.getVersion()));
        pattern.setDurationMinutes(request.getDurationMinutes());
        pattern.setActive(Boolean.TRUE);

        List<SmeExamPatternSection> sections = new ArrayList<>();
        for (SmeExamPatternUpsertRequest.SubjectPattern subject : request.getSubjects()) {
            if (subject == null || subject.getSubjectId() == null || subject.getSections() == null) {
                continue;
            }
            for (SmeExamPatternUpsertRequest.SectionPattern section : subject.getSections()) {
                if (section == null) {
                    continue;
                }
                SmeExamPatternSection entity = new SmeExamPatternSection();
                entity.setPattern(pattern);
                entity.setSubjectId(subject.getSubjectId());
                entity.setSectionName(section.getSectionName() == null ? null : section.getSectionName().trim());
                entity.setQuestionType(normalizeQuestionType(section.getQuestionType()));
                entity.setQuestionCount(section.getQuestionCount());
                entity.setMarksPerQuestion(section.getMarksPerQuestion());
                entity.setNegativeMarks(section.getNegativeMarks() == null ? null : section.getNegativeMarks().intValue());
                sections.add(entity);
            }
        }

        if (sections.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "at least one section is required");
        }

        pattern.setSections(sections);
        SmeExamPattern saved = patternRepository.saveAndFlush(pattern);
        clearPatternCache(examCode);
        Map<Long, String> subjectNames = new HashMap<>();
        for (SmeExamPatternUpsertRequest.SubjectPattern subject : request.getSubjects()) {
            if (subject != null && subject.getSubjectId() != null && subject.getSubjectName() != null) {
                subjectNames.put(subject.getSubjectId(), subject.getSubjectName());
            }
        }
        return toResponse(saved, saved.getSections(), subjectNames);
    }

    // Purpose: Handles the resolveExamIdByCodeStrict operation for this feature.
    // Inputs: String examCode
    // Output: Long
    public Long resolveExamIdByCodeStrict(String examCode) {
        Long examId = resolveExamIdByCodeLenient(examCode);
        if (examId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid examCode: " + examCode);
        }
        return examId;
    }

    // Purpose: Handles the resolveExamIdByCodeLenient operation for this feature.
    // Inputs: String examCode
    // Output: Long
    public Long resolveExamIdByCodeLenient(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            return null;
        }
        String normalizedInput = normalizeExamToken(examCode);
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT id, name FROM exams");
            for (Map<String, Object> row : rows) {
                String name = row.get("name") == null ? "" : row.get("name").toString();
                if (canonicalExamCode(name).equalsIgnoreCase(examCode.trim())
                        || normalizeExamToken(name).equals(normalizedInput)) {
                    return ((Number) row.get("id")).longValue();
                }
            }
        } catch (Exception ignored) {
            // No legacy exams table in this environment; fixed SME exams can still be used.
        }
        return null;
    }

    // Purpose: Handles the buildFallbackPattern operation for this feature.
    // Inputs: String examCode
    // Output: SmeExamPatternResponse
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

        Map<Long, String> subjectLookup = loadSubjectLookupByExamId(examId);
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
        for (Map.Entry<Long, String> entry : subjectLookup.entrySet()) {
            Long subjectId = entry.getKey();
            String subjectName = entry.getValue();
            Integer count = subjectId == null ? null : subjectCounts.getOrDefault(subjectId, null);
            SmeExamPatternResponse.SubjectPattern subject = new SmeExamPatternResponse.SubjectPattern();
            subject.setSubjectId(subjectId);
            subject.setSubjectName(subjectName);
            // Keep a section entry even when no legacy limit row exists yet, so the API
            // still exposes the subject structure instead of returning an empty sections list.
            SmeExamPatternResponse.SectionPattern section = new SmeExamPatternResponse.SectionPattern();
            section.setSectionName("Section 1");
            section.setQuestionType("MCQ");
            section.setQuestionCount(count != null && count > 0 ? count : 0);
            section.setMarksPerQuestion(1);
            section.setNegativeMarks(BigDecimal.ZERO);
            subject.setSections(List.of(section));
            subjects.add(subject);
        }
        response.setSubjects(subjects);
        return response;
    }

    // Purpose: Returns the fixed SME exam pattern for the 14 supported entrance exams.
    // Inputs: String examCode
    // Output: SmeExamPatternResponse
    private SmeExamPatternResponse buildFixedPattern(String examCode) {
        FixedExamPatternSpec spec = resolveFixedPatternSpec(examCode);
        if (spec == null) {
            return null;
        }

        Long examId = resolveExamIdByCodeLenient(examCode);
        Map<String, Long> subjectIds = examId == null ? Map.of() : loadSubjectIdsByExamId(examId);

        SmeExamPatternResponse response = new SmeExamPatternResponse();
        response.setExamCode(examCode.trim().toUpperCase(Locale.ROOT));
        response.setExamName(spec.examName());
        response.setVersion("FIXED");
        response.setDurationMinutes(spec.durationMinutes());

        List<SmeExamPatternResponse.SubjectPattern> subjects = new ArrayList<>();
        for (FixedSubjectSpec subjectSpec : spec.subjects()) {
            SmeExamPatternResponse.SubjectPattern subject = new SmeExamPatternResponse.SubjectPattern();
            subject.setSubjectId(resolveSubjectId(subjectIds, subjectSpec.aliases()));
            subject.setSubjectName(subjectSpec.subjectName());

            List<SmeExamPatternResponse.SectionPattern> sections = new ArrayList<>();
            for (FixedSectionSpec sectionSpec : subjectSpec.sections()) {
                SmeExamPatternResponse.SectionPattern section = new SmeExamPatternResponse.SectionPattern();
                section.setSectionName(sectionSpec.sectionName());
                section.setQuestionType(sectionSpec.questionType());
                section.setQuestionCount(sectionSpec.questionCount());
                section.setMarksPerQuestion(sectionSpec.marksPerQuestion());
                section.setNegativeMarks(sectionSpec.negativeMarks());
                sections.add(section);
            }
            subject.setSections(sections);
            subjects.add(subject);
        }
        response.setSubjects(subjects);
        return response;
    }

    // Purpose: Handles the toResponse operation for this feature.
    // Inputs: SmeExamPattern pattern, List<SmeExamPatternSection> sections
    // Output: SmeExamPatternResponse
    private SmeExamPatternResponse toResponse(SmeExamPattern pattern,
                                              List<SmeExamPatternSection> sections,
                                              Map<Long, String> fallbackSubjectNames) {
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
            if (subjectName == null && fallbackSubjectNames != null) {
                subjectName = fallbackSubjectNames.get(subjectId);
            }
            List<SmeExamPatternResponse.SectionPattern> sectionPatterns = entry.getValue().stream()
                    .sorted(Comparator.comparing(SmeExamPatternSection::getSectionName, Comparator.nullsFirst(String::compareToIgnoreCase)))
                    .map(section -> {
                        SmeExamPatternResponse.SectionPattern dto = new SmeExamPatternResponse.SectionPattern();
                        dto.setSectionName(section.getSectionName());
                        dto.setQuestionType(section.getQuestionType());
                        dto.setQuestionCount(section.getQuestionCount());
                        dto.setMarksPerQuestion(section.getMarksPerQuestion());
                        dto.setNegativeMarks(section.getNegativeMarks() == null
                                ? null
                                : BigDecimal.valueOf(section.getNegativeMarks()));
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

    private String resolvePatternExamName(Long examId, String requestedExamName, String examCode) {
        if (requestedExamName != null && !requestedExamName.isBlank()) {
            return requestedExamName.trim();
        }
        if (examId == null) {
            FixedExamPatternSpec fixed = resolveFixedPatternSpec(examCode);
            return fixed == null ? examCode : fixed.examName();
        }
        String resolved = jdbcTemplate.query(
                "SELECT name FROM exams WHERE id = ?",
                rs -> rs.next() ? rs.getString("name") : null,
                examId
        );
        return resolved == null || resolved.isBlank() ? examCode : resolved;
    }

    // Purpose: Handles the resolveSubjectNames operation for this feature.
    // Inputs: List<Long> subjectIds
    // Output: Map<Long, String>
    private Map<Long, String> resolveSubjectNames(List<Long> subjectIds) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return Map.of();
        }
<<<<<<< HEAD
        try {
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
        } catch (Exception ignored) {
            return Map.of();
        }
=======
        String inClause = subjectIds.stream().map(id -> "?").collect(Collectors.joining(","));
        List<Object> params = new ArrayList<>(subjectIds);
        Map<Long, String> names = new HashMap<>();
        mergeSubjectRows(names, querySubjectRows(
                "SELECT s.subject_id AS id, s.subject_name AS name "
                        + "FROM subject s "
                        + "WHERE s.subject_id IN (" + inClause + ")",
                params.toArray()
        ));
        mergeSubjectRows(names, querySubjectRows(
                "SELECT id, name FROM subjects WHERE id IN (" + inClause + ")",
                params.toArray()
        ));
        return names;
>>>>>>> a67a92147eb51b49f8fc327a8cfbf6c83591c2fc
    }

    // Purpose: Handles the normalizeExamToken operation for this feature.
    // Inputs: String value
    // Output: String
    private String normalizeExamToken(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    private String normalizeQuestionType(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String resolvePatternVersion(SmeExamPattern existingPattern, String requestedVersion) {
        if (requestedVersion != null && !requestedVersion.isBlank()) {
            return requestedVersion.trim();
        }
        if (existingPattern != null && existingPattern.getVersion() != null && !existingPattern.getVersion().isBlank()) {
            return existingPattern.getVersion();
        }
        return java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"));
    }

    private void clearPatternCache(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            return;
        }
        patternCache.remove(normalizeExamToken(examCode.trim()));
    }

    // Purpose: Handles the toExamCode operation for this feature.
    // Inputs: String name
    // Output: String
    private String toExamCode(String name) {
        if (name == null) {
            return null;
        }
        return canonicalExamCode(name);
    }

    private String canonicalExamCode(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String normalized = normalizeExamToken(name);
        if (normalized.equals("JEEMAIN") || normalized.equals("JEEMAINS")) {
            return "JEE_MAIN";
        }
        if (normalized.equals("NEET") || normalized.equals("NEETUG")) {
            return "NEET_UG";
        }
        if (normalized.equals("MANIPALMET") || normalized.equals("MANIPAL")) {
            return "MANIPAL_MET";
        }
        if (normalized.equals("TSAPEAPCET")) {
            return "TS_AP_EAPCET";
        }
        if (normalized.equals("MHTCET")) {
            return "MHT_CET";
        }
        if (normalized.equals("COMEDKUGET")) {
            return "COMEDK_UGET";
        }
        if (normalized.equals("JEEADVANCED")) {
            return "JEE_ADVANCED";
        }
        if (normalized.equals("AEEE")) {
            return "AEEE";
        }
        if (normalized.equals("SRMJEE")) {
            return "SRMJEE";
        }
        if (normalized.equals("KCET")) {
            return "KCET";
        }
        if (normalized.equals("WBJEE")) {
            return "WBJEE";
        }
        if (normalized.equals("CGPET")) {
            return "CG_PET";
        }
        return name.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_").replaceAll("_+", "_").replaceAll("^_|_$", "");
    }

    // Purpose: Resolves subject ids for a fixed exam pattern from the subject master table.
    // Inputs: Long examId
    // Output: Map<String, Long>
    private Map<String, Long> loadSubjectIdsByExamId(Long examId) {
        if (examId == null) {
            return Map.of();
        }
<<<<<<< HEAD
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, name FROM subjects WHERE exam_id = ?",
                    examId
            );
            Map<String, Long> subjectIds = new HashMap<>();
            for (Map<String, Object> row : rows) {
                Long id = row.get("id") == null ? null : ((Number) row.get("id")).longValue();
                String name = row.get("name") == null ? null : row.get("name").toString();
                if (id != null && name != null) {
                    subjectIds.put(normalizeExamToken(name), id);
                }
=======
        Map<String, Long> subjectIds = new HashMap<>();
        for (Map.Entry<Long, String> entry : loadSubjectLookupByExamId(examId).entrySet()) {
            Long id = entry.getKey();
            String name = entry.getValue();
            if (id != null && name != null) {
                subjectIds.put(normalizeExamToken(name), id);
>>>>>>> a67a92147eb51b49f8fc327a8cfbf6c83591c2fc
            }
            return subjectIds;
        } catch (Exception ignored) {
            return Map.of();
        }
    }

    // Purpose: Loads the subjects available for a given exam across both the current and legacy schema shapes.
    // Inputs: Long examId
    // Output: Map<Long, String>
    private Map<Long, String> loadSubjectLookupByExamId(Long examId) {
        if (examId == null) {
            return Map.of();
        }
        Map<Long, String> subjectLookup = new LinkedHashMap<>();
        mergeSubjectRows(subjectLookup, querySubjectRows(
                "SELECT s.subject_id AS id, s.subject_name AS name "
                        + "FROM exam_subject_mapping esm "
                        + "JOIN subject s ON s.subject_id = esm.subject_id "
                        + "WHERE esm.exam_id = ? "
                        + "ORDER BY s.subject_id",
                examId
        ));
        mergeSubjectRows(subjectLookup, querySubjectRows(
                "SELECT id, name FROM subjects WHERE exam_id = ? ORDER BY id",
                examId
        ));
        return subjectLookup;
    }

    // Purpose: Queries subject rows without letting a missing optional table or column crash the admin pattern endpoint.
    // Inputs: String sql, Object... params
    // Output: List<Map<String, Object>>
    private List<Map<String, Object>> querySubjectRows(String sql, Object... params) {
        try {
            return jdbcTemplate.queryForList(sql, params);
        } catch (Exception ex) {
            return List.of();
        }
    }

    // Purpose: Merges normalized subject rows into a lookup map while preserving the first successful source.
    // Inputs: Map<Long, String> target, List<Map<String, Object>> rows
    // Output: void
    private void mergeSubjectRows(Map<Long, String> target, List<Map<String, Object>> rows) {
        if (target == null || rows == null || rows.isEmpty()) {
            return;
        }
        for (Map<String, Object> row : rows) {
            Long id = row.get("id") == null ? null : ((Number) row.get("id")).longValue();
            String name = row.get("name") == null ? null : row.get("name").toString();
            if (id != null && name != null && !target.containsKey(id)) {
                target.put(id, name);
            }
        }
    }

    // Purpose: Resolves a subject id by checking a subject's primary name and aliases.
    // Inputs: Map<String, Long> subjectIds, List<String> aliases
    // Output: Long
    private Long resolveSubjectId(Map<String, Long> subjectIds, List<String> aliases) {
        if (subjectIds == null || subjectIds.isEmpty() || aliases == null) {
            return null;
        }
        List<Map.Entry<String, Long>> entries = new ArrayList<>(subjectIds.entrySet());
        for (String alias : aliases) {
            String normalizedAlias = normalizeExamToken(alias);
            Long subjectId = subjectIds.get(normalizedAlias);
            if (subjectId != null) {
                return subjectId;
            }
            for (Map.Entry<String, Long> entry : entries) {
                String key = entry.getKey();
                if (key == null) {
                    continue;
                }
                if (key.contains(normalizedAlias) || normalizedAlias.contains(key)) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }

    // Purpose: Resolves fixed-pattern aliases for exam codes entered in different formats.
    // Inputs: String examCode
    // Output: FixedExamPatternSpec
    private FixedExamPatternSpec resolveFixedPatternSpec(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            return null;
        }
        String normalized = normalizeExamToken(examCode);
        FixedExamPatternSpec spec = FIXED_EXAM_PATTERNS.get(normalized);
        if (spec != null) {
            return spec;
        }
        if (normalized.equals("JEEMAIN")) {
            return FIXED_EXAM_PATTERNS.get("JEEMAINS");
        }
        if (normalized.equals("MET") || normalized.equals("MANIPAL")) {
            return FIXED_EXAM_PATTERNS.get("MANIPALMET");
        }
        return null;
    }

    // Purpose: Returns the exams that should always be shown in the SME exam list.
    // Inputs: None
    // Output: List<String>
    private List<String> supportedExamNames() {
        return List.of(
                "JEE Mains",
                "NEET (UG)",
                "BITSAT",
                "TS/AP EAPCET",
                "VITEEE",
                "AEEE",
                "SRMJEE",
                "Manipal MET",
                "MHT CET",
                "KCET",
                "CG PET",
                "WBJEE",
                "JEE Advanced",
                "COMEDK UGET",
                "CPGET"
        );
    }

    // Purpose: Filters out legacy exam labels that should not be shown anymore.
    // Inputs: String examName
    // Output: boolean
    private boolean isHiddenLegacyExam(String examName) {
        String normalized = normalizeExamToken(examName);
        return normalized.contains("EAMCET") || normalized.contains("CUET");
    }

    private static Map<String, FixedExamPatternSpec> createFixedExamPatterns() {
        Map<String, FixedExamPatternSpec> patterns = new HashMap<>();

        patterns.put("JEEMAINS", fixedExam("JEE MAINS", 180,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Sec-A", "MCQ", 20, 4, BigDecimal.ONE),
                        fixedSection("Sec-B", "NAT", 5, 4, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Sec-A", "MCQ", 20, 4, BigDecimal.ONE),
                        fixedSection("Sec-B", "NAT", 5, 4, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Sec-A", "MCQ", 20, 4, BigDecimal.ONE),
                        fixedSection("Sec-B", "NAT", 5, 4, BigDecimal.ZERO))));
        patterns.put("JEEMAIN", patterns.get("JEEMAINS"));

        patterns.put("NEETUG", fixedExam("NEET (UG)", 180,
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 45, 4, BigDecimal.ONE)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 45, 4, BigDecimal.ONE)),
                fixedSubject("Biology", List.of("Biology", "Bio", "Botany", "Zoology"),
                        fixedSection("Section 1", "MCQ", 90, 4, BigDecimal.ONE))));
        patterns.put("NEET", patterns.get("NEETUG"));

        patterns.put("BITSAT", fixedExam("BITSAT", 180,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 40, 3, BigDecimal.ONE)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 30, 3, BigDecimal.ONE)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 30, 3, BigDecimal.ONE)),
                fixedSubject("English & LR", List.of("English & LR", "English and LR", "English and Logical Reasoning", "English", "LR", "Logical Reasoning"),
                        fixedSection("Section 1", "MCQ", 30, 3, BigDecimal.ONE))));

        patterns.put("TSAPEAPCET", fixedExam("TS/AP EAPCET", 180,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 80, 1, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 40, 1, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 40, 1, BigDecimal.ZERO))));

        patterns.put("VITEEE", fixedExam("VITEEE", 150,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 40, 4, BigDecimal.ONE)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 35, 4, BigDecimal.ONE)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 35, 4, BigDecimal.ONE)),
                fixedSubject("Aptitude", List.of("Aptitude"),
                        fixedSection("Section 1", "MCQ", 10, 4, BigDecimal.ONE)),
                fixedSubject("English", List.of("English"),
                        fixedSection("Section 1", "MCQ", 5, 4, BigDecimal.ONE))));

        patterns.put("AEEE", fixedExam("AEEE", 150,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 40, 3, BigDecimal.ONE)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 25, 3, BigDecimal.ONE)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 20, 3, BigDecimal.ONE)),
                fixedSubject("Aptitude", List.of("Aptitude"),
                        fixedSection("Section 1", "MCQ", 10, 3, BigDecimal.ONE)),
                fixedSubject("English", List.of("English"),
                        fixedSection("Section 1", "MCQ", 5, 3, BigDecimal.ONE))));

        patterns.put("SRMJEE", fixedExam("SRMJEE", 150,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 40, 1, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 35, 1, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 35, 1, BigDecimal.ZERO)),
                fixedSubject("Aptitude & English", List.of("Aptitude & English", "Aptitude", "English"),
                        fixedSection("Section 1", "MCQ", 20, 1, BigDecimal.ZERO))));

        patterns.put("MANIPALMET", fixedExam("MANIPAL(MET)", 120,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("MCQ", "MCQ", 15, 4, BigDecimal.ONE),
                        fixedSection("NAT", "NAT", 5, 4, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("MCQ", "MCQ", 10, 4, BigDecimal.ONE),
                        fixedSection("NAT", "NAT", 5, 4, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("MCQ", "MCQ", 10, 4, BigDecimal.ONE),
                        fixedSection("NAT", "NAT", 5, 4, BigDecimal.ZERO)),
                fixedSubject("English", List.of("English"),
                        fixedSection("Section 1", "MCQ", 10, 4, BigDecimal.ONE))));

        patterns.put("MHTCET", fixedExam("MHTCET", 180,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 50, 2, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 50, 1, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 50, 1, BigDecimal.ZERO))));

        patterns.put("KCET", fixedExam("KCET", 80,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 60, 1, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 60, 1, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 60, 1, BigDecimal.ZERO))));

        patterns.put("CGPET", fixedExam("CGPET", 180,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 50, 1, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 50, 1, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 50, 1, BigDecimal.ZERO))));

        patterns.put("WBJEE", fixedExam("WBJEE", 240,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths"),
                        fixedSection("Paper-I Cat-1", "MCQ", 50, 1, bd("0.25")),
                        fixedSection("Paper-I Cat-2", "MCQ", 15, 2, bd("0.50")),
                        fixedSection("Paper-I Cat-3", "MCQ", 10, 2, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Paper-II Cat-1", "MCQ", 30, 1, bd("0.25")),
                        fixedSection("Paper-II Cat-2", "MCQ", 5, 2, bd("0.50")),
                        fixedSection("Paper-II Cat-3", "MCQ", 5, 2, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Paper-II Cat-1", "MCQ", 30, 1, bd("0.25")),
                        fixedSection("Paper-II Cat-2", "MCQ", 5, 2, bd("0.50")),
                        fixedSection("Paper-II Cat-3", "MCQ", 5, 2, BigDecimal.ZERO))));

        patterns.put("JEEADVANCED", fixedExam("JEE ADVANCED", 360,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Paper 1 - Sec 1", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 1 - Sec 2", "MULTI_CORRECT", 3, 4, BigDecimal.valueOf(2)),
                        fixedSection("Paper 1 - Sec 3", "NAT", 6, 4, BigDecimal.ZERO),
                        fixedSection("Paper 1 - Sec 4", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 2 - Sec 1", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 2 - Sec 2", "MULTI_CORRECT", 4, 4, BigDecimal.valueOf(2)),
                        fixedSection("Paper 2 - Sec 3", "NAT", 8, 4, BigDecimal.ZERO),
                        fixedSection("Paper 2 - Sec 4", "MCQ", 4, 3, BigDecimal.ONE)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Paper 1 - Sec 1", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 1 - Sec 2", "MULTI_CORRECT", 3, 4, BigDecimal.valueOf(2)),
                        fixedSection("Paper 1 - Sec 3", "NAT", 6, 4, BigDecimal.ZERO),
                        fixedSection("Paper 1 - Sec 4", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 2 - Sec 1", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 2 - Sec 2", "MULTI_CORRECT", 4, 4, BigDecimal.valueOf(2)),
                        fixedSection("Paper 2 - Sec 3", "NAT", 8, 4, BigDecimal.ZERO),
                        fixedSection("Paper 2 - Sec 4", "MCQ", 4, 3, BigDecimal.ONE)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Paper 1 - Sec 1", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 1 - Sec 2", "MULTI_CORRECT", 3, 4, BigDecimal.valueOf(2)),
                        fixedSection("Paper 1 - Sec 3", "NAT", 6, 4, BigDecimal.ZERO),
                        fixedSection("Paper 1 - Sec 4", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 2 - Sec 1", "MCQ", 4, 3, BigDecimal.ONE),
                        fixedSection("Paper 2 - Sec 2", "MULTI_CORRECT", 4, 4, BigDecimal.valueOf(2)),
                        fixedSection("Paper 2 - Sec 3", "NAT", 8, 4, BigDecimal.ZERO),
                        fixedSection("Paper 2 - Sec 4", "MCQ", 4, 3, BigDecimal.ONE))));

        patterns.put("COMEDKUGET", fixedExam("COMEDK UGET", 180,
                fixedSubject("Mathematics", List.of("Mathematics", "Maths", "Math"),
                        fixedSection("Section 1", "MCQ", 60, 1, BigDecimal.ZERO)),
                fixedSubject("Physics", List.of("Physics"),
                        fixedSection("Section 1", "MCQ", 60, 1, BigDecimal.ZERO)),
                fixedSubject("Chemistry", List.of("Chemistry"),
                        fixedSection("Section 1", "MCQ", 60, 1, BigDecimal.ZERO))));

        return patterns;
    }

    private static FixedExamPatternSpec fixedExam(String examName, int durationMinutes, FixedSubjectSpec... subjects) {
        return new FixedExamPatternSpec(examName, durationMinutes, List.of(subjects));
    }

    private static FixedSubjectSpec fixedSubject(String subjectName, List<String> aliases, FixedSectionSpec... sections) {
        return new FixedSubjectSpec(subjectName, aliases, List.of(sections));
    }

    private static FixedSectionSpec fixedSection(String sectionName, String questionType, int questionCount, int marksPerQuestion, BigDecimal negativeMarks) {
        return new FixedSectionSpec(sectionName, questionType, questionCount, marksPerQuestion, negativeMarks);
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    private record FixedExamPatternSpec(String examName, int durationMinutes, List<FixedSubjectSpec> subjects) {
    }

    private record FixedSubjectSpec(String subjectName, List<String> aliases, List<FixedSectionSpec> sections) {
    }

    private record FixedSectionSpec(String sectionName,
                                    String questionType,
                                    int questionCount,
                                    int marksPerQuestion,
                                    BigDecimal negativeMarks) {
    }

    private static final Map<String, FixedExamPatternSpec> FIXED_EXAM_PATTERNS = createFixedExamPatterns();
}
