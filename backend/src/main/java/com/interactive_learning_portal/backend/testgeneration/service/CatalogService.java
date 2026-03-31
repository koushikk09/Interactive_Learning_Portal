/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;

@Service
public class CatalogService {

    private static final long LOOKUP_CACHE_TTL_MILLIS = 60_000L;

    private final SubjectRepository subjectRepository;
    private final JdbcTemplate jdbcTemplate;
    private final ConcurrentMap<Long, CachedValue<List<Topic>>> topicsCache = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, CachedValue<List<Chapter>>> chaptersCache = new ConcurrentHashMap<>();
    private volatile CachedValue<List<Subject>> subjectsCache;

    public CatalogService(SubjectRepository subjectRepository,
            JdbcTemplate jdbcTemplate) {
        this.subjectRepository = subjectRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Purpose: Handles the getAllSubjects operation for this feature.
    // Inputs: None
    // Output: List<Subject>
    public List<Subject> getAllSubjects() {
        CachedValue<List<Subject>> cached = subjectsCache;
        long now = System.currentTimeMillis();
        if (cached != null && cached.isFresh(now)) {
            return cached.value();
        }
        synchronized (this) {
            cached = subjectsCache;
            now = System.currentTimeMillis();
            if (cached == null || !cached.isFresh(now)) {
                subjectsCache = new CachedValue<>(subjectRepository.findAll(), now);
            }
            return subjectsCache.value();
        }
    }

    // Purpose: Handles the getTopicsBySubject operation for this feature.
    // Inputs: Long subjectId
    // Output: List<Topic>
    public List<Topic> getTopicsBySubject(Long subjectId) {
        validateSubject(subjectId);
        CachedValue<List<Topic>> cached = topicsCache.get(subjectId);
        long now = System.currentTimeMillis();
        if (cached != null && cached.isFresh(now)) {
            return cached.value();
        }
        List<Topic> topics = jdbcTemplate.query(
                "SELECT t.id, t.name AS title " +
                        "FROM TOPICS t " +
                        "WHERE t.subject_id = ? " +
                        "ORDER BY t.id",
                (rs, rowNum) -> {
                    Topic topic = new Topic();
                    topic.setId(rs.getLong("id"));
                    topic.setName(rs.getString("title"));
                    return topic;
                },
                subjectId
        );
        topicsCache.put(subjectId, new CachedValue<>(List.copyOf(topics), now));
        return topics;
    }

    // Purpose: Handles the getTopicsBySubjectName operation for this feature.
    // Inputs: String subjectName
    // Output: List<Topic>
    public List<Topic> getTopicsBySubjectName(String subjectName) {
        if (isBlank(subjectName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectName is required");
        }
        Subject matchedSubject = findSubjectByName(subjectName.trim());
        return getTopicsBySubject(matchedSubject.getId());
    }

    // Purpose: Handles the getChaptersByTopic operation for this feature.
    // Inputs: Long subjectId, Long topicId
    // Output: List<Chapter>
    public List<Chapter> getChaptersByTopic(Long subjectId, Long topicId) {
        validateSubjectAndTopic(subjectId, topicId);
        CachedValue<List<Chapter>> cached = chaptersCache.get(topicId);
        long now = System.currentTimeMillis();
        if (cached != null && cached.isFresh(now)) {
            return cached.value();
        }
        List<Chapter> chapters = jdbcTemplate.query(
                "SELECT c.id, c.name AS title " +
                        "FROM CHAPTERS c " +
                        "WHERE c.topic_id = ? " +
                        "ORDER BY c.id",
                (rs, rowNum) -> {
                    Chapter chapter = new Chapter();
                    chapter.setId(rs.getLong("id"));
                    chapter.setName(rs.getString("title"));
                    return chapter;
                },
                topicId
        );
        chaptersCache.put(topicId, new CachedValue<>(List.copyOf(chapters), now));
        return chapters;
    }

    // Purpose: Handles the getChaptersBySubjectAndTopic operation for this feature.
    // Inputs: Long subjectId, Long topicId
    // Output: List<Chapter>
    public List<Chapter> getChaptersBySubjectAndTopic(Long subjectId, Long topicId) {
        return getChaptersByTopic(subjectId, topicId);
    }

    // Purpose: Handles the getChaptersBySubjectAndTopicName operation for this feature.
    // Inputs: String subjectName, String topicName
    // Output: List<Chapter>
    public List<Chapter> getChaptersBySubjectAndTopicName(String subjectName, String topicName) {
        if (isBlank(subjectName) || isBlank(topicName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectName and topicName are required");
        }
        Subject matchedSubject = findSubjectByName(subjectName.trim());
        List<Topic> topics = getTopicsBySubject(matchedSubject.getId());
        Topic matchedTopic = findTopicByName(topics, topicName.trim());
        return getChaptersByTopic(matchedSubject.getId(), matchedTopic.getId());
    }

    // Purpose: Handles the validateSubject operation for this feature.
    // Inputs: Long subjectId
    // Output: Subject
    public Subject validateSubject(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Invalid subjectId: " + subjectId));
    }

    // Purpose: Handles the validateSubjectAndTopic operation for this feature.
    // Inputs: Long subjectId, Long topicId
    // Output: Topic
    public Topic validateSubjectAndTopic(Long subjectId, Long topicId) {
        Subject subject = validateSubject(subjectId);
        Integer topicCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TOPICS WHERE id = ?",
                Integer.class,
                topicId
        );
        if (topicCount == null || topicCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid topicId: " + topicId);
        }

        Integer scopedTopicCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) " +
                        "FROM TOPICS t " +
                        "WHERE t.id = ? AND t.subject_id = ?",
                Integer.class,
                topicId,
                subject.getId()
        );
        if (scopedTopicCount == null || scopedTopicCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Topic does not belong to subject");
        }

        Topic topic = new Topic();
        topic.setId(topicId);
        return topic;
    }

    // Purpose: Handles the validateSubjectTopicAndChapter operation for this feature.
    // Inputs: Long subjectId, Long topicId, Long chapterId
    // Output: Chapter
    public Chapter validateSubjectTopicAndChapter(Long subjectId,
            Long topicId,
            Long chapterId) {
        validateSubjectAndTopic(subjectId, topicId);

        Integer chapterCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM CHAPTERS WHERE id = ?",
                Integer.class,
                chapterId
        );
        if (chapterCount == null || chapterCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid chapterId: " + chapterId);
        }

        List<Chapter> chapters = jdbcTemplate.query(
                "SELECT c.id, c.name AS title " +
                        "FROM CHAPTERS c " +
                        "WHERE c.id = ? AND c.topic_id = ?",
                (rs, rowNum) -> {
                    Chapter chapter = new Chapter();
                    chapter.setId(rs.getLong("id"));
                    chapter.setName(rs.getString("title"));
                    return chapter;
                },
                chapterId,
                topicId
        );
        if (chapters.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chapter does not belong to topic");
        }

        return chapters.get(0);
    }

    // Purpose: Handles the resolveCatalogContext operation for this feature.
    // Inputs: Long subjectId, Long topicId, Long chapterId, String subjectName, String topicName, String chapterName
    // Output: CatalogContext
    public CatalogContext resolveCatalogContext(Long subjectId,
                                                Long topicId,
                                                Long chapterId,
                                                String subjectName,
                                                String topicName,
                                                String chapterName) {
        if (subjectId != null && topicId != null && chapterId != null) {
            Chapter chapter = validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
            Subject subject = validateSubject(subjectId);
            Topic topic = jdbcTemplate.query(
                    "SELECT t.id, t.name AS title FROM topics t WHERE t.id = ?",
                    rs -> rs.next() ? mapTopic(rs.getLong("id"), rs.getString("title")) : null,
                    topicId
            );
            if (topic == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid topicId: " + topicId);
            }
            return new CatalogContext(subject.getId(), subject.getName(), topic.getId(), topic.getName(),
                    chapter.getId(), chapter.getName());
        }

        if (isBlank(subjectName) || isBlank(topicName) || isBlank(chapterName)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide either subjectId/topicId/chapterId or subjectName/topicName/chapterName"
            );
        }

        Subject matchedSubject = findSubjectByName(subjectName.trim());
        List<Topic> topics = getTopicsBySubject(matchedSubject.getId());
        Topic matchedTopic = findTopicByNameOrNull(topics, topicName.trim());
        Chapter matchedChapter;

        if (matchedTopic != null) {
            List<Chapter> chapters = getChaptersByTopic(matchedSubject.getId(), matchedTopic.getId());
            matchedChapter = findChapterByName(chapters, chapterName.trim());
        } else {
            // Fallback: if topic text does not match, infer topic using subject + chapter chain.
            List<ChapterTopicRow> rows = getChapterTopicRowsBySubject(matchedSubject.getId());
            ChapterTopicRow row = findChapterTopicByChapterName(rows, chapterName.trim());
            matchedChapter = new Chapter();
            matchedChapter.setId(row.chapterId());
            matchedChapter.setName(row.chapterTitle());
            matchedTopic = mapTopic(row.topicId(), row.topicTitle());
        }

        return new CatalogContext(
                matchedSubject.getId(),
                matchedSubject.getName(),
                matchedTopic.getId(),
                matchedTopic.getName(),
                matchedChapter.getId(),
                matchedChapter.getName()
        );
    }

    // Purpose: Handles the mapTopic operation for this feature.
    // Inputs: Long id, String title
    // Output: Topic
    private Topic mapTopic(Long id, String title) {
        Topic topic = new Topic();
        topic.setId(id);
        topic.setName(title);
        return topic;
    }

    // Purpose: Handles the isBlank operation for this feature.
    // Inputs: String value
    // Output: boolean
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Purpose: Handles the resolveSubjectByName operation for this feature.
    // Inputs: String subjectName
    // Output: Subject
    public Subject resolveSubjectByName(String subjectName) {
        if (isBlank(subjectName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectName is required");
        }
        return findSubjectByName(subjectName.trim());
    }

    // Purpose: Handles the findSubjectByName operation for this feature.
    // Inputs: String subjectName
    // Output: Subject
    private Subject findSubjectByName(String subjectName) {
        List<Subject> subjects = getAllSubjects();
        Subject best = null;
        int bestScore = -1;
        for (Subject subject : subjects) {
            int score = scoreMatch(subjectName, subject.getName());
            if (score > bestScore) {
                bestScore = score;
                best = subject;
            }
        }
        if (best == null || bestScore <= 0) {
            List<String> available = new ArrayList<>();
            for (Subject subject : subjects) {
                available.add(subject.getName());
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No matching subject found for '" + subjectName + "'. Available subjects: " + String.join(", ", available)
            );
        }
        return best;
    }

    // Purpose: Handles the findTopicByName operation for this feature.
    // Inputs: List<Topic> topics, String topicName
    // Output: Topic
    private Topic findTopicByName(List<Topic> topics, String topicName) {
        Topic best = null;
        int bestScore = -1;
        for (Topic topic : topics) {
            int score = scoreMatch(topicName, topic.getName());
            if (score > bestScore) {
                bestScore = score;
                best = topic;
            }
        }
        if (best == null || bestScore <= 0) {
            List<String> available = new ArrayList<>();
            for (Topic topic : topics) {
                available.add(topic.getName());
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No matching topic found for '" + topicName + "'. Available topics: " + String.join(", ", available)
            );
        }
        return best;
    }

    // Purpose: Handles the findTopicByNameOrNull operation for this feature.
    // Inputs: List<Topic> topics, String topicName
    // Output: Topic
    private Topic findTopicByNameOrNull(List<Topic> topics, String topicName) {
        Topic best = null;
        int bestScore = -1;
        for (Topic topic : topics) {
            int score = scoreMatch(topicName, topic.getName());
            if (score > bestScore) {
                bestScore = score;
                best = topic;
            }
        }
        return bestScore > 0 ? best : null;
    }

    // Purpose: Handles the findChapterByName operation for this feature.
    // Inputs: List<Chapter> chapters, String chapterName
    // Output: Chapter
    private Chapter findChapterByName(List<Chapter> chapters, String chapterName) {
        Chapter best = null;
        int bestScore = -1;
        for (Chapter chapter : chapters) {
            int score = scoreMatch(chapterName, chapter.getName());
            if (score > bestScore) {
                bestScore = score;
                best = chapter;
            }
        }
        if (best == null || bestScore <= 0) {
            List<String> available = new ArrayList<>();
            for (Chapter chapter : chapters) {
                available.add(chapter.getName());
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No matching chapter found for '" + chapterName + "'. Available chapters: " + String.join(", ", available)
            );
        }
        return best;
    }

    // Purpose: Handles the scoreMatch operation for this feature.
    // Inputs: String input, String candidate
    // Output: int
    private int scoreMatch(String input, String candidate) {
        if (candidate == null) {
            return -1;
        }
        String normalizedInput = normalize(input);
        String normalizedCandidate = normalize(candidate);
        if (normalizedInput.isEmpty() || normalizedCandidate.isEmpty()) {
            return -1;
        }
        if (normalizedInput.equals(normalizedCandidate)) {
            return 3;
        }
        if (normalizedCandidate.contains(normalizedInput) || normalizedInput.contains(normalizedCandidate)) {
            return 2;
        }
        String[] inputTokens = normalizedInput.split(" ");
        String[] candidateTokens = normalizedCandidate.split(" ");
        int overlap = 0;
        for (String inToken : inputTokens) {
            for (String canToken : candidateTokens) {
                if (inToken.equals(canToken) && !inToken.isBlank()) {
                    overlap++;
                    break;
                }
            }
        }
        return overlap > 0 ? 1 : 0;
    }

    // Purpose: Handles the normalize operation for this feature.
    // Inputs: String value
    // Output: String
    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ");
    }

    // Purpose: Handles the getChapterTopicRowsBySubject operation for this feature.
    // Inputs: Long subjectId
    // Output: List<ChapterTopicRow>
    private List<ChapterTopicRow> getChapterTopicRowsBySubject(Long subjectId) {
        return jdbcTemplate.query(
                "SELECT c.id AS chapter_id, c.name AS chapter_title, t.id AS topic_id, t.name AS topic_title " +
                        "FROM chapters c " +
                        "JOIN topics t ON c.topic_id = t.id " +
                        "WHERE t.subject_id = ?",
                (rs, rowNum) -> new ChapterTopicRow(
                        rs.getLong("chapter_id"),
                        rs.getString("chapter_title"),
                        rs.getLong("topic_id"),
                        rs.getString("topic_title")
                ),
                subjectId
        );
    }

    // Purpose: Handles the findChapterTopicByChapterName operation for this feature.
    // Inputs: List<ChapterTopicRow> rows, String chapterName
    // Output: ChapterTopicRow
    private ChapterTopicRow findChapterTopicByChapterName(List<ChapterTopicRow> rows, String chapterName) {
        ChapterTopicRow best = null;
        int bestScore = -1;
        for (ChapterTopicRow row : rows) {
            int score = scoreMatch(chapterName, row.chapterTitle());
            if (score > bestScore) {
                bestScore = score;
                best = row;
            }
        }
        if (best == null || bestScore <= 0) {
            List<String> available = new ArrayList<>();
            for (ChapterTopicRow row : rows) {
                available.add(row.chapterTitle());
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No matching chapter found for '" + chapterName + "'. Available chapters: " + String.join(", ", available)
            );
        }
        return best;
    }

    public record CatalogContext(Long subjectId,
                                 String subjectName,
                                 Long topicId,
                                 String topicName,
                                 Long chapterId,
                                 String chapterName) {
    }

    private record ChapterTopicRow(Long chapterId,
                                   String chapterTitle,
                                   Long topicId,
                                   String topicTitle) {
    }

    private record CachedValue<T>(T value, long loadedAt) {
        private boolean isFresh(long now) {
            return now - loadedAt < LOOKUP_CACHE_TTL_MILLIS;
        }
    }
}
