/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollCreateRequest;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollVoteRequest;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.Poll;
import com.interactive_learning_portal.backend.liveclass.entity.PollVote;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.repository.AttendanceRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.repository.PollRepository;
import com.interactive_learning_portal.backend.liveclass.repository.PollVoteRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
// Feature: Liveclass module component
public class PollService {

// Section: Fields and dependencies

    private final PollRepository pollRepository;
    private final PollVoteRepository voteRepository;
    private final LiveClassRepository liveClassRepository;
    private final AttendanceRepository attendanceRepository;
    private final ObjectMapper objectMapper;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: PollRepository pollRepository, PollVoteRepository voteRepository, LiveClassRepository liveClassRepository, AttendanceRepository attendanceRepository, ObjectMapper objectMapper
 * Output: Instance of class
 */
    public PollService(PollRepository pollRepository,
                       PollVoteRepository voteRepository,
                       LiveClassRepository liveClassRepository,
                       AttendanceRepository attendanceRepository,
                       ObjectMapper objectMapper) {
        this.pollRepository = pollRepository;
        this.voteRepository = voteRepository;
        this.liveClassRepository = liveClassRepository;
        this.attendanceRepository = attendanceRepository;
        this.objectMapper = objectMapper;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: PollCreateRequest request
 * Output: PollResponse
 */
    public PollResponse createPoll(PollCreateRequest request) {
        validateCreateRequest(request);

        LiveClass liveClass = liveClassRepository.findById(request.getLiveClassId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Live class not found"));
        ensureLiveClassIsOngoing(liveClass);

        Poll poll = new Poll();
        poll.setLiveClass(liveClass);
        poll.setQuestion(request.getQuestion().trim());
        poll.setOptionsJson(writeOptions(request.getOptions()));

        // Backward-compatible writes for legacy DB schema with non-null option1/option2 columns.
        poll.setOption1(request.getOptions().get(0));
        poll.setOption2(request.getOptions().get(1));
        poll.setOption3(request.getOptions().size() > 2 ? request.getOptions().get(2) : null);

        poll.setActive(true);

        Poll saved = pollRepository.save(poll);
        return toResponse(saved);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long pollId, PollVoteRequest request
 * Output: PollResponse
 */
    public PollResponse vote(Long pollId, PollVoteRequest request) {
        if (request.getStudentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required");
        }

        if (request.getOption() == null || request.getOption().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "option is required");
        }

        Poll poll = getPollEntity(pollId);
        if (!Boolean.TRUE.equals(poll.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poll is closed");
        }
        ensureLiveClassIsOngoing(poll.getLiveClass());
        ensureStudentJoined(poll.getLiveClass().getId(), request.getStudentId());

        List<String> options = readOptions(poll);
        if (!options.contains(request.getOption())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid option selected");
        }

        PollVote vote = voteRepository.findByPoll_IdAndStudent_Id(pollId, request.getStudentId())
                .orElseGet(PollVote::new);
        vote.setPoll(poll);
        vote.setStudentId(request.getStudentId());
        vote.setSelectedOption(request.getOption());
        voteRepository.save(vote);

        return toResponse(poll);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long pollId
 * Output: PollResponse
 */
    public PollResponse closePoll(Long pollId) {
        Poll poll = getPollEntity(pollId);
        poll.setActive(false);
        return toResponse(pollRepository.save(poll));
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long pollId
 * Output: PollResponse
 */
    public PollResponse getById(Long pollId) {
        return toResponse(getPollEntity(pollId));
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId
 * Output: List<PollResponse>
 */
    public List<PollResponse> getByLiveClass(Long liveClassId) {
        return pollRepository.findByLiveClass_IdOrderByCreatedAtDesc(liveClassId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long pollId
 * Output: Poll
 */
    private Poll getPollEntity(Long pollId) {
        return pollRepository.findById(pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poll not found"));
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: PollCreateRequest request
 * Output: void
 */
    private void validateCreateRequest(PollCreateRequest request) {
        if (request.getLiveClassId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "liveClassId is required");
        }

        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
        }

        if (request.getOptions() == null || request.getOptions().size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least 2 options are required");
        }

        boolean hasBlank = request.getOptions().stream().anyMatch(option -> option == null || option.isBlank());
        if (hasBlank) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poll options cannot be blank");
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClass liveClass
 * Output: void
 */
    private void ensureLiveClassIsOngoing(LiveClass liveClass) {
        if (liveClass.getStatus() != LiveClassStatus.ONGOING || !Boolean.TRUE.equals(liveClass.getIsLive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Polls are available only during live broadcast");
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId, Long studentId
 * Output: void
 */
    private void ensureStudentJoined(Long liveClassId, Long studentId) {
        boolean joined = attendanceRepository
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .isPresent();
        if (!joined) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Join the class before voting in polls");
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Poll poll
 * Output: PollResponse
 */
    private PollResponse toResponse(Poll poll) {
        List<String> options = readOptions(poll);
        List<PollVote> votes = voteRepository.findByPoll_Id(poll.getId());

        Map<String, Long> voteCount = new LinkedHashMap<>();
        for (String option : options) {
            long count = votes.stream().filter(v -> option.equals(v.getSelectedOption())).count();
            voteCount.put(option, count);
        }

        PollResponse response = new PollResponse();
        response.setId(poll.getId());
        response.setLiveClassId(poll.getLiveClass().getId());
        response.setQuestion(poll.getQuestion());
        response.setOptions(options);
        response.setVotes(voteCount);
        response.setActive(poll.getActive());
        response.setCreatedAt(poll.getCreatedAt());
        return response;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Poll poll
 * Output: List<String>
 */
    private List<String> readOptions(Poll poll) {
        String json = poll.getOptionsJson();
        if (json == null || json.isBlank()) {
            return fromLegacyColumns(poll);
        }

        try {
            List<String> parsed = objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
            if (parsed == null || parsed.isEmpty()) {
                return fromLegacyColumns(poll);
            }
            return parsed;
        } catch (JsonProcessingException exception) {
            return fromLegacyColumns(poll);
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Poll poll
 * Output: List<String>
 */
    private List<String> fromLegacyColumns(Poll poll) {
        return java.util.stream.Stream.of(poll.getOption1(), poll.getOption2(), poll.getOption3())
                .filter(option -> option != null && !option.isBlank())
                .collect(Collectors.toList());
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: List<String> options
 * Output: String
 */
    private String writeOptions(List<String> options) {
        try {
            return objectMapper.writeValueAsString(options);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize poll options", exception);
        }
    }
}

