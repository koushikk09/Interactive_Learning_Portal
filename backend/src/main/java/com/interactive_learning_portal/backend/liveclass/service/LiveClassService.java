package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassCountsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassDetailsResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import com.interactive_learning_portal.backend.liveclass.dto.LiveClassSummaryResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.realtime.LiveClassEventPublisher;
import com.interactive_learning_portal.backend.liveclass.repository.AttendanceRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRecordingRepository;
import com.interactive_learning_portal.backend.liveclass.repository.PollRepository;
import com.interactive_learning_portal.backend.liveclass.util.RoomIdGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class LiveClassService {

    private final LiveClassRepository liveRepo;
    private final AttendanceRepository attendanceRepo;
    private final LiveClassEventPublisher eventPublisher;
    private final PollRepository pollRepo;
    private final LiveClassRecordingRepository recordingRepo;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final AttendanceService attendanceService;
    private final AccessControlService accessControl;

    @Value("${zego.app-id}")
    private long zegoAppId;

    @Value("${zego.server-secret}")
    private String zegoServerSecret;

    @Value("${zego.server-url}")
    private String zegoServerUrl;

    public LiveClassService(LiveClassRepository liveRepo,
                            AttendanceRepository attendanceRepo,
                            LiveClassEventPublisher eventPublisher,
                            PollRepository pollRepo,
                            LiveClassRecordingRepository recordingRepo,
                            TeacherRepository teacherRepository,
                            CourseRepository courseRepository,
                            SubjectRepository subjectRepository,
                            AttendanceService attendanceService,
                            AccessControlService accessControl) {
        this.liveRepo = liveRepo;
        this.attendanceRepo = attendanceRepo;
        this.eventPublisher = eventPublisher;
        this.pollRepo = pollRepo;
        this.recordingRepo = recordingRepo;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.attendanceService = attendanceService;
        this.accessControl = accessControl;
    }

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
        return enrichDisplayNames(saved);
    }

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
        return enrichDisplayNames(saved);
    }

    public LiveClass startMeeting(Long id) {
        LiveClass liveClass = getById(id);

        if (liveClass.getStatus() == LiveClassStatus.COMPLETED || liveClass.getStatus() == LiveClassStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completed or cancelled class cannot be started");
        }

        if (liveClass.getScheduledTime() != null && LocalDateTime.now().isBefore(liveClass.getScheduledTime())) {
            // Allow instructors to start early; update scheduled time so the session can go live.
            liveClass.setScheduledTime(LocalDateTime.now());
        }
        if (liveClass.getScheduledTime() == null) {
            liveClass.setScheduledTime(LocalDateTime.now());
        }

        liveClass.setStatus(LiveClassStatus.ONGOING);
        liveClass.setIsLive(Boolean.TRUE);
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_STARTED", saved.getId());
        return enrichDisplayNames(saved);
    }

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
        return enrichDisplayNames(saved);
    }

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
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) existing.setTitle(request.getTitle());
        if (request.getScheduledTime() != null) {
            if (request.getScheduledTime().isBefore(LocalDateTime.now().minusMinutes(1))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Scheduled time must be future");
            }
            existing.setScheduledTime(request.getScheduledTime());
        }
        if (request.getDurationMinutes() != null && request.getDurationMinutes() > 0) {
            existing.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getMeetingLink() != null && !request.getMeetingLink().trim().isEmpty()) {
            existing.setMeetingLink(request.getMeetingLink());
        }
        if (request.getAllowRecording() != null) {
            existing.setAllowRecording(request.getAllowRecording());
        }

        validateForeignKeys(existing);
        return enrichDisplayNames(liveRepo.save(existing));
    }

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

    public LiveClass getById(Long id) {
        LiveClass liveClass = liveRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Live class not found"));
        return enrichDisplayNames(liveClass);
    }

    public List<LiveClass> getAll() {
        return enrichDisplayNames(liveRepo.findAll());
    }

    public List<LiveClass> getAll(Pageable pageable) {
        return enrichDisplayNames(liveRepo.findAll(pageable).getContent());
    }

    public List<LiveClass> getUpcoming() {
        return enrichDisplayNames(liveRepo.findByStatus(LiveClassStatus.UPCOMING));
    }

    public List<LiveClass> getUpcoming(Pageable pageable) {
        return enrichDisplayNames(liveRepo.findByStatus(LiveClassStatus.UPCOMING, pageable).getContent());
    }

    public List<LiveClass> getOngoing() {
        return enrichDisplayNames(liveRepo.findByStatus(LiveClassStatus.ONGOING));
    }

    public List<LiveClass> getOngoing(Pageable pageable) {
        return enrichDisplayNames(liveRepo.findByStatus(LiveClassStatus.ONGOING, pageable).getContent());
    }

    public List<LiveClass> getCompleted() {
        return enrichDisplayNames(liveRepo.findByStatus(LiveClassStatus.COMPLETED));
    }

    public List<LiveClass> getCompleted(Pageable pageable) {
        return enrichDisplayNames(liveRepo.findByStatus(LiveClassStatus.COMPLETED, pageable).getContent());
    }

    public Pageable latestPage(int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = size < 1 ? 5 : Math.min(size, 100);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "scheduledTime"));
    }

    public LiveClassCountsResponse getCounts(Long liveClassId) {
        getById(liveClassId);
        long pollCount = pollRepo.countByLiveClass_Id(liveClassId);
        return new LiveClassCountsResponse(liveClassId, pollCount);
    }

    public LiveClassSummaryResponse getSessionSummary(Long liveClassId) {
        LiveClass liveClass = getById(liveClassId);
        return toSummary(liveClass);
    }

    public LiveClassDetailsResponse getSessionDetails(Long liveClassId) {
        LiveClass liveClass = getById(liveClassId);

        LiveClassDetailsResponse response = new LiveClassDetailsResponse();
        response.setSummary(toSummary(liveClass));
        response.setTitle(liveClass.getTitle());
        response.setSubjectId(liveClass.getSubjectId());
        response.setScheduledTime(liveClass.getScheduledTime());
        response.setDurationMinutes(liveClass.getDurationMinutes());
        response.setRecordingDurationMinutes(liveClass.getRecordingDurationMinutes());

        List<Attendance> attendances = attendanceService.refreshStatuses(liveClassId);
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

    public List<LiveClassSummaryResponse> getSessionSummaries(LiveClassStatus status) {
        List<LiveClass> classes = status == null ? liveRepo.findAll() : liveRepo.findByStatus(status);
        return classes.stream().map(this::toSummary).collect(Collectors.toList());
    }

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

        if (liveClass.getStatus() == LiveClassStatus.ONGOING && liveClass.getScheduledTime() != null) {
            long minutes = Math.max(0, Duration.between(liveClass.getScheduledTime(), LocalDateTime.now()).toMinutes());
            summary.setStartedMinutesAgo(minutes);
        }

        return summary;
    }

    private void ensureRoomId(LiveClass liveClass) {
        if (liveClass.getMeetingLink() == null || liveClass.getMeetingLink().trim().isEmpty()) {
            liveClass.setMeetingLink(RoomIdGenerator.generate());
        }
    }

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
                    && !name.trim().isEmpty()
                    && (teacherFilter.isEmpty() || teacherFilter.contains(teacher.getId()))) {
                teachers.add(new LiveClassLookupResponse.LookupItem(teacher.getId(), name));
            }
        });

        List<LiveClassLookupResponse.LookupItem> courses = courseRepository.findAll().stream()
                .filter(course -> course.getTitle() != null
                        && !course.getTitle().trim().isEmpty()
                        && (courseFilter.isEmpty() || courseFilter.contains(course.getId())))
                .map(course -> new LiveClassLookupResponse.LookupItem(course.getId(), course.getTitle()))
                .collect(Collectors.toList());

        List<LiveClassLookupResponse.LookupItem> subjects = subjectRepository.findAll().stream()
                .filter(subject -> subject.getName() != null
                        && !subject.getName().trim().isEmpty()
                        && (subjectFilter.isEmpty() || subjectFilter.contains(subject.getId())))
                .map(subject -> new LiveClassLookupResponse.LookupItem(subject.getId(), subject.getName()))
                .collect(Collectors.toList());

        return new LiveClassLookupResponse(teachers, courses, subjects);
    }

    private Set<Long> toFilterSet(List<Long> rawIds) {
        if (rawIds == null || rawIds.isEmpty()) {
            return Collections.emptySet();
        }
        return rawIds.stream().filter(id -> id != null && id > 0).collect(Collectors.toSet());
    }

    private List<LiveClass> enrichDisplayNames(List<LiveClass> classes) {
        if (classes == null || classes.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> teacherNames = Collections.emptyMap();
        try {
            teacherNames = teacherRepository.findAllById(
                            classes.stream()
                                    .map(LiveClass::getTeacherId)
                                    .filter(id -> id != null && id > 0)
                                    .collect(Collectors.toSet()))
                    .stream()
                    .collect(Collectors.toMap(
                            teacher -> teacher.getId(),
                            teacher -> teacher.getUser() != null && teacher.getUser().getFullName() != null
                                    ? teacher.getUser().getFullName()
                                    : "Teacher " + teacher.getId()
                    ));
        } catch (Exception ex) {
            teacherNames = Collections.emptyMap();
        }

        Map<Long, String> courseNames = courseRepository.findAllById(
                        classes.stream()
                                .map(LiveClass::getCourseId)
                                .filter(id -> id != null && id > 0)
                                .collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(
                        course -> course.getId(),
                        course -> course.getTitle() != null ? course.getTitle() : "Course " + course.getId()
                ));

        Map<Long, String> subjectNames = subjectRepository.findAllById(
                        classes.stream()
                                .map(LiveClass::getSubjectId)
                                .filter(id -> id != null && id > 0)
                                .collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(
                        subject -> subject.getId(),
                        subject -> subject.getName() != null ? subject.getName() : "Subject " + subject.getId()
                ));

        for (LiveClass liveClass : classes) {
            enrichDisplayNames(liveClass, courseNames, subjectNames, teacherNames);
        }
        return classes;
    }

    private LiveClass enrichDisplayNames(LiveClass liveClass) {
        if (liveClass == null) {
            return null;
        }
        return enrichDisplayNames(liveClass, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    private LiveClass enrichDisplayNames(LiveClass liveClass,
                                         Map<Long, String> courseNames,
                                         Map<Long, String> subjectNames,
                                         Map<Long, String> teacherNames) {
        if (liveClass == null) {
            return null;
        }

        Long courseId = liveClass.getCourseId();
        if (courseId != null) {
            liveClass.setCourseName(courseNames.getOrDefault(courseId, "Course " + courseId));
        }

        Long subjectId = liveClass.getSubjectId();
        if (subjectId != null) {
            liveClass.setSubjectName(subjectNames.getOrDefault(subjectId, "Subject " + subjectId));
        }

        Long teacherId = liveClass.getTeacherId();
        if (teacherId != null) {
            liveClass.setTeacherName(teacherNames.getOrDefault(teacherId, "Teacher " + teacherId));
        }

        return liveClass;
    }

    public Map<String, Object> issueZegoRoomAccess(Long classId,
                                                  String roomId,
                                                  String userId,
                                                  String userName,
                                                  String role,
                                                  Long actorUserId,
                                                  String actorRole) {
        String normalizedRole = accessControl.normalizeRole(role);

        LiveClass liveClass = getById(classId);
        String resolvedRoomId = resolveRoomId(roomId, liveClass.getMeetingLink(), liveClass.getId());
        if (liveClass.getMeetingLink() != null
                && !liveClass.getMeetingLink().trim().isEmpty()
                && !liveClass.getMeetingLink().equals(resolvedRoomId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid room for class");
        }

        long requesterId = accessControl.requireActorUserId(actorUserId);
        String normalizedActorRole = accessControl.normalizeRole(actorRole);
        if (!normalizedRole.equals(normalizedActorRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Actor role does not match requested room role");
        }

        Long requestedUserId = parseUserId(userId);
        if (requestedUserId == null || requestedUserId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid userId is required");
        }
        accessControl.requireSelf(requesterId, requestedUserId, "user");

        String streamId = buildStreamId(normalizedRole, userId);
        String payload = buildPayload(resolvedRoomId, streamId, normalizedRole);
        TokenInfo token = generateToken04(
                zegoAppId,
                String.valueOf(requestedUserId),
                zegoServerSecret,
                60 * 60 * 24,
                payload
        );
        if (token.error.code != ErrorCode.SUCCESS) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, token.error.message);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("appId", zegoAppId);
        response.put("serverUrl", zegoServerUrl);
        response.put("roomId", resolvedRoomId);
        response.put("streamId", streamId);
        response.put("token", token.data);
        response.put("userId", String.valueOf(requestedUserId));
        response.put("userName", userName == null || userName.trim().isEmpty() ? streamId : userName);
        response.put("role", normalizedRole);
        response.put("expiresAt", Instant.now().plusSeconds(60L * 60L * 24L).toString());
        Map<String, Object> roomConfig = new LinkedHashMap<>();
        roomConfig.put("token", token.data);
        roomConfig.put("isUserStatusNotify", true);
        roomConfig.put("maxMemberCount", 500);
        response.put("roomConfig", roomConfig);
        return response;
    }

    public Map<String, Object> getZegoHealth() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("serverUrl", zegoServerUrl);
        result.put("configured", zegoAppId > 0 && zegoServerSecret != null && zegoServerSecret.length() == 32);
        result.put("message", "ZegoCloud configuration loaded");
        return result;
    }

    private static String resolveRoomId(String requestRoomId, String meetingLink, Long classId) {
        String room = requestRoomId == null ? "" : requestRoomId.trim();
        if (!room.trim().isEmpty()) {
            return room;
        }
        room = meetingLink == null ? "" : meetingLink.trim();
        if (!room.trim().isEmpty()) {
            return room;
        }
        return "class-" + classId;
    }

    private static Long parseUserId(String userId) {
        if (userId == null) {
            return null;
        }
        try {
            return Long.parseLong(userId.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String buildStreamId(String role, String userId) {
        String safeUserId = sanitize(userId);
        return "teacher".equals(role) ? "teacher-" + safeUserId : "student-" + safeUserId;
    }

    private static String buildPayload(String roomId, String streamId, String role) {
        String privilegeJson = "{"
                + "\"1\":1,"
                + "\"2\":" + ("teacher".equals(role) ? 1 : 0)
                + "}";
        String streamListJson = "teacher".equals(role)
                ? "[\"" + sanitize(streamId) + "\"]"
                : "[]";
        return "{"
                + "\"room_id\":\"" + sanitize(roomId) + "\","
                + "\"privilege\":" + privilegeJson + ","
                + "\"stream_id_list\":" + streamListJson
                + "}";
    }

    private static String sanitize(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.trim().isEmpty()) {
            trimmed = String.valueOf(System.currentTimeMillis());
        }
        return trimmed.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static final String VERSION_FLAG = "04";
    private static final int IV_LENGTH = 16;
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";

    private static TokenInfo generateToken04(long appId, String userId, String secret, int effectiveTimeInSeconds, String payload) {
        TokenInfo token = new TokenInfo();

        if (appId == 0) {
            token.error.code = ErrorCode.ILLEGAL_APP_ID;
            token.error.message = "illegal appId";
            return token;
        }
        if (userId == null || userId.trim().isEmpty() || userId.length() > 64) {
            token.error.code = ErrorCode.ILLEGAL_USER_ID;
            token.error.message = "illegal userId";
            return token;
        }
        if (secret == null || secret.trim().isEmpty() || secret.length() != 32) {
            token.error.code = ErrorCode.ILLEGAL_SECRET;
            token.error.message = "illegal secret";
            return token;
        }
        if (effectiveTimeInSeconds <= 0) {
            token.error.code = ErrorCode.ILLEGAL_EFFECTIVE_TIME;
            token.error.message = "effectiveTimeInSeconds must > 0";
            return token;
        }

        byte[] ivBytes = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(ivBytes);

        long nowTime = System.currentTimeMillis() / 1000;
        long expireTime = nowTime + effectiveTimeInSeconds;
        int nonce = new Random().nextInt();
        String content = "{"
                + "\"app_id\":" + appId + ","
                + "\"user_id\":\"" + escapeJson(userId) + "\","
                + "\"ctime\":" + nowTime + ","
                + "\"expire\":" + expireTime + ","
                + "\"nonce\":" + nonce + ","
                + "\"payload\":\"" + escapeJson(payload == null ? "" : payload) + "\""
                + "}";

        try {
            byte[] contentBytes = encrypt(content.getBytes("UTF-8"), secret.getBytes(), ivBytes);
            ByteBuffer buffer = ByteBuffer.wrap(new byte[contentBytes.length + IV_LENGTH + 12]);
            buffer.order(ByteOrder.BIG_ENDIAN);
            buffer.putLong(expireTime);
            packBytes(ivBytes, buffer);
            packBytes(contentBytes, buffer);
            token.data = VERSION_FLAG + Base64.getEncoder().encodeToString(buffer.array());
            token.error.code = ErrorCode.SUCCESS;
        } catch (Exception ex) {
            token.error.code = ErrorCode.OTHER;
            token.error.message = String.valueOf(ex);
        }
        return token;
    }

    private static byte[] encrypt(byte[] content, byte[] secretKey, byte[] ivBytes) throws Exception {
        SecretKeySpec key = new SecretKeySpec(secretKey, "AES");
        IvParameterSpec iv = new IvParameterSpec(ivBytes);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        return cipher.doFinal(content == null ? new byte[]{} : content);
    }

    private static void packBytes(byte[] buffer, ByteBuffer target) {
        target.putShort((short) buffer.length);
        target.put(buffer);
    }

    private static String escapeJson(String value) {
        String safe = value == null ? "" : value;
        return safe.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private enum ErrorCode {
        SUCCESS,
        ILLEGAL_APP_ID,
        ILLEGAL_USER_ID,
        ILLEGAL_SECRET,
        ILLEGAL_EFFECTIVE_TIME,
        OTHER
    }

    private static final class ErrorInfo {
        private ErrorCode code = ErrorCode.SUCCESS;
        private String message = "";
    }

    private static final class TokenInfo {
        private String data = "";
        private final ErrorInfo error = new ErrorInfo();
    }
}

