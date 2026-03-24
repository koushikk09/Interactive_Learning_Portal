/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassCountsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassDetailsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassSummaryResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.realtime.LiveClassEventPublisher;
import com.interactive_learning_portal.backend.liveclass.repository.AttendanceRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRecordingRepository;
import com.interactive_learning_portal.backend.liveclass.repository.PollRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizRepository;
import com.interactive_learning_portal.backend.liveclass.util.RoomIdGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
// Feature: Liveclass module component
public class LiveClassService {

// Section: Fields and dependencies

    private final LiveClassRepository liveRepo;
    private final AttendanceRepository attendanceRepo;
    private final LiveClassEventPublisher eventPublisher;
    private final PollRepository pollRepo;
    private final QuizRepository quizRepo;
    private final LiveClassRecordingRepository recordingRepo;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final AttendanceService attendanceService;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: LiveClassRepository liveRepo, AttendanceRepository attendanceRepo, LiveClassEventPublisher eventPublisher, PollRepository pollRepo, QuizRepository quizRepo, LiveClassRecordingRepository recordingRepo, TeacherRepository teacherRepository, CourseRepository courseRepository, SubjectRepository subjectRepository, AttendanceService attendanceService
 * Output: Instance of class
 */
    public LiveClassService(LiveClassRepository liveRepo,
                            AttendanceRepository attendanceRepo,
                            LiveClassEventPublisher eventPublisher,
                            PollRepository pollRepo,
                            QuizRepository quizRepo,
                            LiveClassRecordingRepository recordingRepo,
                            TeacherRepository teacherRepository,
                            CourseRepository courseRepository,
                            SubjectRepository subjectRepository,
                            AttendanceService attendanceService) {
        this.liveRepo = liveRepo;
        this.attendanceRepo = attendanceRepo;
        this.eventPublisher = eventPublisher;
        this.pollRepo = pollRepo;
        this.quizRepo = quizRepo;
        this.recordingRepo = recordingRepo;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.attendanceService = attendanceService;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClass liveClass
 * Output: LiveClass
 */
    public LiveClass createInstantMeeting(LiveClass liveClass) {
        validateForeignKeys(liveClass);
        ensureRoomId(liveClass);
        liveClass.setScheduledTime(LocalDateTime.now());
        liveClass.setStatus(LiveClassStatus.ONGOING);
        liveClass.setIsLive(Boolean.TRUE);
        if (liveClass.getDurationMinutes() == null || liveClass.getDurationMinutes() < 1) {
            liveClass.setDurationMinutes(60);
        }
        if (liveClass.getAllowRecording() == null) {
            liveClass.setAllowRecording(Boolean.FALSE);
        }
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_CREATED", saved.getId());
        return saved;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClass liveClass
 * Output: LiveClass
 */
    public LiveClass scheduleMeeting(LiveClass liveClass) {
        validateForeignKeys(liveClass);
        if (liveClass.getScheduledTime() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scheduled time required");
        }

        if (liveClass.getScheduledTime().isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scheduled time must be future");
        }

        ensureRoomId(liveClass);
        if (liveClass.getDurationMinutes() == null || liveClass.getDurationMinutes() < 1) {
            liveClass.setDurationMinutes(60);
        }
        if (liveClass.getAllowRecording() == null) {
            liveClass.setAllowRecording(Boolean.FALSE);
        }
        liveClass.setStatus(LiveClassStatus.UPCOMING);
        liveClass.setIsLive(Boolean.FALSE);
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_CREATED", saved.getId());
        return saved;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long id
 * Output: LiveClass
 */
    public LiveClass startMeeting(Long id) {
        LiveClass liveClass = getById(id);

        if (liveClass.getStatus() == LiveClassStatus.COMPLETED || liveClass.getStatus() == LiveClassStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completed or cancelled class cannot be started");
        }

        if (liveClass.getScheduledTime() != null && LocalDateTime.now().isBefore(liveClass.getScheduledTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Class cannot be started before scheduled time: " + liveClass.getScheduledTime());
        }

        liveClass.setStatus(LiveClassStatus.ONGOING);
        liveClass.setIsLive(Boolean.TRUE);
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_STARTED", saved.getId());
        return saved;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long id
 * Output: LiveClass
 */
    public LiveClass endMeeting(Long id) {
        LiveClass liveClass = getById(id);

        if (liveClass.getStatus() != LiveClassStatus.ONGOING && !Boolean.TRUE.equals(liveClass.getIsLive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only live class can be ended");
        }

        liveClass.setStatus(LiveClassStatus.COMPLETED);
        liveClass.setIsLive(Boolean.FALSE);
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_ENDED", saved.getId());
        return saved;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long id, Long studentId
 * Output: LiveClass
 */
    public LiveClass joinAsStudent(Long id, Long studentId) {
        LiveClass liveClass = getById(id);
        if (liveClass.getStatus() == LiveClassStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cancelled class cannot be joined");
        }
        if (studentId != null && studentId > 0) {
            attendanceService.trackJoin(id, studentId);
        }
        return liveClass;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long id
 * Output: void
 */
    public void deleteScheduledLiveClass(Long id) {
        LiveClass liveClass = getById(id);

        if (Boolean.TRUE.equals(liveClass.getIsLive()) || liveClass.getStatus() == LiveClassStatus.ONGOING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Live class cannot be deleted");
        }

        liveClass.setStatus(LiveClassStatus.CANCELLED);
        liveClass.setIsLive(Boolean.FALSE);
        liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_CANCELLED", id);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long id, LiveClass request
 * Output: LiveClass
 */
    public LiveClass updateMeeting(Long id, LiveClass request) {
        LiveClass existing = getById(id);

        if (existing.getStatus() != LiveClassStatus.UPCOMING || Boolean.TRUE.equals(existing.getIsLive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only non-live UPCOMING class can be updated");
        }

        if (request.getCourseId() != null) existing.setCourseId(request.getCourseId());
        if (request.getSubjectId() != null) existing.setSubjectId(request.getSubjectId());
        if (request.getTeacherId() != null) existing.setTeacherId(request.getTeacherId());
        if (request.getTitle() != null && !request.getTitle().isBlank()) existing.setTitle(request.getTitle());
        if (request.getScheduledTime() != null) {
            if (request.getScheduledTime().isBefore(LocalDateTime.now().minusMinutes(1))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Scheduled time must be future");
            }
            existing.setScheduledTime(request.getScheduledTime());
        }
        if (request.getDurationMinutes() != null && request.getDurationMinutes() > 0) {
            existing.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getMeetingLink() != null && !request.getMeetingLink().isBlank()) {
            existing.setMeetingLink(request.getMeetingLink());
        }
        if (request.getAllowRecording() != null) {
            existing.setAllowRecording(request.getAllowRecording());
        }

        validateForeignKeys(existing);
        return liveRepo.save(existing);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId
 * Output: AttendanceReportResponse
 */
    public AttendanceReportResponse getAttendanceReport(Long liveClassId) {
        getById(liveClassId);

        long total = attendanceRepo.countByLiveClass_Id(liveClassId);
        long present = attendanceRepo.countByLiveClass_IdAndStatus(
                liveClassId, AttendanceStatus.PRESENT);
        long left = attendanceRepo.countByLiveClass_IdAndStatus(
                liveClassId, AttendanceStatus.LEFT);
        long absent = attendanceRepo.countByLiveClass_IdAndStatus(
                liveClassId, AttendanceStatus.ABSENT);

        return new AttendanceReportResponse(
                liveClassId,
                total,
                present,
                left,
                absent
        );
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long courseId
 * Output: AttendanceReportResponse
 */
    public AttendanceReportResponse getAttendanceReportByCourse(Long courseId) {
        List<LiveClass> classes = liveRepo.findByCourse_Id(courseId);

        if (classes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No classes found for this course");
        }

        long totalStudents = 0;
        long totalPresent = 0;
        long totalLeft = 0;
        long totalAbsent = 0;

        for (LiveClass liveClass : classes) {
            Long id = liveClass.getId();
            totalStudents += attendanceRepo.countByLiveClass_Id(id);
            totalPresent += attendanceRepo.countByLiveClass_IdAndStatus(id, AttendanceStatus.PRESENT);
            totalLeft += attendanceRepo.countByLiveClass_IdAndStatus(id, AttendanceStatus.LEFT);
            totalAbsent += attendanceRepo.countByLiveClass_IdAndStatus(id, AttendanceStatus.ABSENT);
        }

        return new AttendanceReportResponse(
                courseId,
                totalStudents,
                totalPresent,
                totalLeft,
                totalAbsent
        );
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long id
 * Output: LiveClass
 */
    public LiveClass getById(Long id) {
        return liveRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Live class not found"));
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: None
 * Output: List<LiveClass>
 */
    public List<LiveClass> getAll() {
        return liveRepo.findAll();
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Pageable pageable
 * Output: List<LiveClass>
 */
    public List<LiveClass> getAll(Pageable pageable) {
        return liveRepo.findAll(pageable).getContent();
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: None
 * Output: List<LiveClass>
 */
    public List<LiveClass> getUpcoming() {
        return liveRepo.findByStatus(LiveClassStatus.UPCOMING);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Pageable pageable
 * Output: List<LiveClass>
 */
    public List<LiveClass> getUpcoming(Pageable pageable) {
        return liveRepo.findByStatus(LiveClassStatus.UPCOMING, pageable).getContent();
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: None
 * Output: List<LiveClass>
 */
    public List<LiveClass> getOngoing() {
        return liveRepo.findByStatus(LiveClassStatus.ONGOING);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Pageable pageable
 * Output: List<LiveClass>
 */
    public List<LiveClass> getOngoing(Pageable pageable) {
        return liveRepo.findByStatus(LiveClassStatus.ONGOING, pageable).getContent();
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: None
 * Output: List<LiveClass>
 */
    public List<LiveClass> getCompleted() {
        return liveRepo.findByStatus(LiveClassStatus.COMPLETED);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Pageable pageable
 * Output: List<LiveClass>
 */
    public List<LiveClass> getCompleted(Pageable pageable) {
        return liveRepo.findByStatus(LiveClassStatus.COMPLETED, pageable).getContent();
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: int page, int size
 * Output: Pageable
 */
    public Pageable latestPage(int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = size < 1 ? 5 : Math.min(size, 100);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "scheduledTime"));
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId
 * Output: LiveClassCountsResponse
 */
    public LiveClassCountsResponse getCounts(Long liveClassId) {
        getById(liveClassId);
        long pollCount = pollRepo.countByLiveClass_Id(liveClassId);
        long quizCount = quizRepo.countByLiveClass_Id(liveClassId);
        long activeQuizCount = quizRepo.countByLiveClass_IdAndIsActiveTrue(liveClassId);
        return new LiveClassCountsResponse(liveClassId, pollCount, quizCount, activeQuizCount);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId
 * Output: LiveClassSummaryResponse
 */
    public LiveClassSummaryResponse getSessionSummary(Long liveClassId) {
        LiveClass liveClass = getById(liveClassId);
        return toSummary(liveClass);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId
 * Output: LiveClassDetailsResponse
 */
    public LiveClassDetailsResponse getSessionDetails(Long liveClassId) {
        LiveClass liveClass = getById(liveClassId);

        LiveClassDetailsResponse response = new LiveClassDetailsResponse();
        response.setSummary(toSummary(liveClass));
        response.setTitle(liveClass.getTitle());
        response.setSubjectId(liveClass.getSubjectId());
        response.setScheduledTime(liveClass.getScheduledTime());
        response.setDurationMinutes(liveClass.getDurationMinutes());
        response.setRecordingDurationMinutes(liveClass.getRecordingDurationMinutes());

        var attendances = attendanceService.refreshStatuses(liveClassId);
        response.setTotalAttendance((long) attendances.size());
        response.setPresentCount(attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count());
        response.setLeftCount(attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.LEFT).count());
        response.setAbsentCount(attendances.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count());
        response.setRecordingCount(recordingRepo.countByLiveClass_Id(liveClassId));
        response.setTotalAttended(liveClass.getTotalAttended());
        response.setAttendancePercentage(liveClass.getAttendancePercentage());
        Long subjectId = liveClass.getSubjectId();
        if (subjectId != null) {
            subjectRepository.findById(subjectId)
                    .map(subject -> subject.getName())
                    .ifPresent(response::setSubjectName);
        }

        return response;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClassStatus status
 * Output: List<LiveClassSummaryResponse>
 */
    public List<LiveClassSummaryResponse> getSessionSummaries(LiveClassStatus status) {
        List<LiveClass> classes = status == null ? liveRepo.findAll() : liveRepo.findByStatus(status);
        return classes.stream().map(this::toSummary).toList();
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClass liveClass
 * Output: LiveClassSummaryResponse
 */
    private LiveClassSummaryResponse toSummary(LiveClass liveClass) {
        Long liveClassId = liveClass.getId();
        LiveClassSummaryResponse summary = new LiveClassSummaryResponse();
        summary.setLiveClassId(liveClassId);
        summary.setTitle(liveClass.getTitle());
        summary.setCourseId(liveClass.getCourseId());
        summary.setSubjectId(liveClass.getSubjectId());
        summary.setTeacherId(liveClass.getTeacherId());
        summary.setStatus(liveClass.getStatus());
        summary.setScheduledTime(liveClass.getScheduledTime());
        summary.setDurationMinutes(liveClass.getDurationMinutes());
        summary.setIsLive(liveClass.getIsLive());
        summary.setPollCount(pollRepo.countByLiveClass_Id(liveClassId));
        summary.setQuizCount(quizRepo.countByLiveClass_Id(liveClassId));
        summary.setActiveQuizCount(quizRepo.countByLiveClass_IdAndIsActiveTrue(liveClassId));

        if (liveClass.getStatus() == LiveClassStatus.ONGOING && liveClass.getScheduledTime() != null) {
            long minutes = Math.max(0, Duration.between(liveClass.getScheduledTime(), LocalDateTime.now()).toMinutes());
            summary.setStartedMinutesAgo(minutes);
        }

        return summary;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClass liveClass
 * Output: void
 */
    private void ensureRoomId(LiveClass liveClass) {
        if (liveClass.getMeetingLink() == null || liveClass.getMeetingLink().isBlank()) {
            liveClass.setMeetingLink(RoomIdGenerator.generate());
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClass liveClass
 * Output: void
 */
    private void validateForeignKeys(LiveClass liveClass) {
        Long teacherId = liveClass.getTeacherId();
        Long courseId = liveClass.getCourseId();
        Long subjectId = liveClass.getSubjectId();

        if (teacherId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "teacherId is required");
        }
        if (courseId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "courseId is required");
        }
        if (subjectId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId is required");
        }

        if (!teacherRepository.existsById(teacherId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid teacherId: " + teacherId);
        }
        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid courseId: " + courseId);
        }
        if (!subjectRepository.existsById(subjectId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid subjectId: " + subjectId);
        }
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: List<Long> teacherIds, List<Long> courseIds, List<Long> subjectIds
 * Output: LiveClassLookupResponse
 */
    public LiveClassLookupResponse getLookupData(List<Long> teacherIds,
                                                 List<Long> courseIds,
                                                 List<Long> subjectIds) {
        Set<Long> teacherFilter = toFilterSet(teacherIds);
        Set<Long> courseFilter = toFilterSet(courseIds);
        Set<Long> subjectFilter = toFilterSet(subjectIds);

        List<LiveClassLookupResponse.LookupItem> teachers = new ArrayList<>();
        teacherRepository.findAll().forEach(teacher -> {
            String name = teacher.getUser() != null ? teacher.getUser().getFullName() : null;
            if (name != null
                    && !name.isBlank()
                    && (teacherFilter.isEmpty() || teacherFilter.contains(teacher.getId()))) {
                teachers.add(new LiveClassLookupResponse.LookupItem(teacher.getId(), name));
            }
        });

        List<LiveClassLookupResponse.LookupItem> courses = courseRepository.findAll().stream()
                .filter(course -> course.getTitle() != null
                        && !course.getTitle().isBlank()
                        && (courseFilter.isEmpty() || courseFilter.contains(course.getId())))
                .map(course -> new LiveClassLookupResponse.LookupItem(course.getId(), course.getTitle()))
                .toList();

        List<LiveClassLookupResponse.LookupItem> subjects = subjectRepository.findAll().stream()
                .filter(subject -> subject.getName() != null
                        && !subject.getName().isBlank()
                        && (subjectFilter.isEmpty() || subjectFilter.contains(subject.getId())))
                .map(subject -> new LiveClassLookupResponse.LookupItem(subject.getId(), subject.getName()))
                .toList();

        return new LiveClassLookupResponse(teachers, courses, subjects);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: List<Long> rawIds
 * Output: Set<Long>
 */
    private Set<Long> toFilterSet(List<Long> rawIds) {
        if (rawIds == null || rawIds.isEmpty()) {
            return Set.of();
        }
        return rawIds.stream().filter(id -> id != null && id > 0).collect(Collectors.toSet());
    }
}

