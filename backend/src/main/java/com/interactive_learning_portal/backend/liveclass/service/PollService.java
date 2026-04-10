package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollCreateRequest;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollVoteRequest;
import com.interactive_learning_portal.backend.liveclass.entity.Poll;
import com.interactive_learning_portal.backend.liveclass.entity.PollVote;
import com.interactive_learning_portal.backend.liveclass.repository.PollRepository;
import com.interactive_learning_portal.backend.liveclass.repository.PollVoteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * FIX: Added @Transactional at the class level.
 *
 * Without @Transactional, accessing poll.getLiveClassId() (which calls
 * poll.liveClass.getId() on a LAZY-loaded association) threw
 * LazyInitializationException after the JPA session was closed.
 * This caused every vote() call to fail with a 500 error.
 */
@Service
@Transactional
public class PollService {

    private final PollRepository pollRepository;
    private final PollVoteRepository pollVoteRepository;
    private final ObjectMapper objectMapper;

    public PollService(PollRepository pollRepository,
                       PollVoteRepository pollVoteRepository,
                       ObjectMapper objectMapper) {
        this.pollRepository = pollRepository;
        this.pollVoteRepository = pollVoteRepository;
        this.objectMapper = objectMapper;
    }

    public PollResponse createPoll(PollCreateRequest request) {
        if (request.getLiveClassId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "liveClassId is required");
        }
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question is required");
        }
        List<String> options = request.getOptions();
        if (options == null || options.size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least two options are required");
        }
        options = dedupeOptions(options);
        if (options.size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poll options must be unique");
        }

        Poll poll = new Poll();
        poll.setLiveClassId(request.getLiveClassId());
        poll.setQuestion(request.getQuestion().trim());

        // Persist options both as named columns and as JSON
        poll.setOption1(options.get(0));
        poll.setOption2(options.get(1));
        if (options.size() > 2) {
            poll.setOption3(options.get(2));
        }

        try {
            poll.setOptionsJson(objectMapper.writeValueAsString(options));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize options", e);
        }

        poll.setActive(true);
        Poll saved = pollRepository.save(poll);
        return toResponse(saved);
    }

    public PollResponse vote(Long pollId, PollVoteRequest request) {
        if (request.getStudentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required");
        }
        if (request.getOption() == null || request.getOption().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "option is required");
        }

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poll not found"));

        if (!Boolean.TRUE.equals(poll.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poll is no longer active");
        }

        List<String> validOptions = resolveOptions(poll);
        if (!validOptions.contains(request.getOption())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid option: " + request.getOption());
        }

        // Check if student already voted (upsert — change vote is allowed)
        PollVote vote = pollVoteRepository
                .findByPoll_IdAndStudent_Id(pollId, request.getStudentId())
                .orElse(null);

        if (vote == null) {
            vote = new PollVote();
            vote.setPollId(pollId);
            vote.setStudentId(request.getStudentId());
        }
        vote.setSelectedOption(request.getOption());
        pollVoteRepository.save(vote);

        return toResponse(poll);
    }

    public PollResponse closePoll(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poll not found"));
        poll.setActive(false);
        pollRepository.save(poll);
        return toResponse(poll);
    }

    @Transactional(readOnly = true)
    public PollResponse getById(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poll not found"));
        return toResponse(poll);
    }

    @Transactional(readOnly = true)
    public List<PollResponse> getByLiveClass(Long liveClassId) {
        return pollRepository.findByLiveClass_IdOrderByCreatedAtDesc(liveClassId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Private helpers ────────────────────────────────────────────────────

    private PollResponse toResponse(Poll poll) {
        PollResponse response = new PollResponse();
        response.setId(poll.getId());
        // FIX: use direct field rather than getLiveClass().getId() to avoid lazy load issues
        response.setLiveClassId(poll.getLiveClassId());
        response.setQuestion(poll.getQuestion());
        response.setOptions(resolveOptions(poll));
        response.setActive(poll.getActive());
        response.setCreatedAt(poll.getCreatedAt());
        response.setVotes(tallyVotes(poll));
        return response;
    }

    private List<String> resolveOptions(Poll poll) {
        // Try JSON first, then fall back to named columns
        if (poll.getOptionsJson() != null && !poll.getOptionsJson().isBlank()) {
            try {
                @SuppressWarnings("unchecked")
                List<String> parsed = objectMapper.readValue(poll.getOptionsJson(), List.class);
                if (parsed != null && !parsed.isEmpty()) {
                    return dedupeOptions(parsed);
                }
            } catch (Exception ignored) {
                // fall through to named columns
            }
        }
        List<String> options = new ArrayList<>();
        if (poll.getOption1() != null && !poll.getOption1().isBlank()) options.add(poll.getOption1());
        if (poll.getOption2() != null && !poll.getOption2().isBlank()) options.add(poll.getOption2());
        if (poll.getOption3() != null && !poll.getOption3().isBlank()) options.add(poll.getOption3());
        return dedupeOptions(options);
    }

    private Map<String, Long> tallyVotes(Poll poll) {
        List<String> options = resolveOptions(poll);
        Map<String, Long> tally = new LinkedHashMap<>();
        // Seed all options with 0 so the frontend always gets a complete map
        for (String option : options) {
            tally.put(option, 0L);
        }
        List<PollVote> votes = pollVoteRepository.findByPoll_Id(poll.getId());
        for (PollVote vote : votes) {
            tally.merge(vote.getSelectedOption(), 1L, Long::sum);
        }
        return tally;
    }

    private List<String> dedupeOptions(List<String> options) {
        if (options == null) return new ArrayList<>();
        Map<String, String> unique = new LinkedHashMap<>();
        for (String option : options) {
            if (option == null) continue;
            String trimmed = option.trim();
            if (trimmed.isBlank()) continue;
            String key = trimmed.toLowerCase();
            unique.putIfAbsent(key, trimmed);
        }
        return new ArrayList<>(unique.values());
    }
}
