package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.realtime.LiveClassEventPublisher;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.util.RoomIdGenerator;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LiveClassService {

    private final LiveClassRepository liveRepo;
    private final LiveClassEventPublisher eventPublisher;
    private final AttendanceService attendanceService;

    public LiveClassService(LiveClassRepository liveRepo,
                            LiveClassEventPublisher eventPublisher,
                            AttendanceService attendanceService) {
        this.liveRepo = liveRepo;
        this.eventPublisher = eventPublisher;
        this.attendanceService = attendanceService;
    }

    public LiveClass createInstantMeeting(LiveClass liveClass) {
        validateCreatePayload(liveClass, true);
        ensureCourseAndSubject(liveClass);
        ensureRoomId(liveClass);
        liveClass.setScheduledTime(LocalDateTime.now());
        liveClass.setStatus(LiveClassStatus.ONGOING);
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

    public LiveClass scheduleMeeting(LiveClass liveClass) {
        validateCreatePayload(liveClass, false);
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

        ensureCourseAndSubject(liveClass);
        ensureRoomId(liveClass);
        if (liveClass.getDurationMinutes() == null || liveClass.getDurationMinutes() < 1) {
            liveClass.setDurationMinutes(60);
        }
        if (liveClass.getAllowRecording() == null) {
            liveClass.setAllowRecording(Boolean.FALSE);
        }
        liveClass.setStatus(LiveClassStatus.UPCOMING);
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_CREATED", saved.getId());
        return saved;
    }

    public LiveClass updateMeeting(Long id, LiveClass updates) {
        LiveClass liveClass = getById(id);

        if (liveClass.getStatus() != LiveClassStatus.UPCOMING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only non-live UPCOMING class can be updated");
        }

        if (updates.getCourseId() != null) {
            if (updates.getCourseId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course ID must be a positive number");
            }
            liveClass.setCourseId(updates.getCourseId());
        }
        if (updates.getSubjectId() != null) {
            if (updates.getSubjectId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subject ID must be a positive number");
            }
            liveClass.setSubjectId(updates.getSubjectId());
        }
        if (updates.getTeacherId() != null) {
            if (updates.getTeacherId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Teacher ID must be a positive number");
            }
            liveClass.setTeacherId(updates.getTeacherId());
        }
        if (updates.getTitle() != null && !updates.getTitle().isBlank()) {
            liveClass.setTitle(updates.getTitle().trim());
        }
        if (updates.getScheduledTime() != null) {
            if (updates.getScheduledTime().isBefore(LocalDateTime.now().minusMinutes(1))) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Scheduled time must be future");
            }
            liveClass.setScheduledTime(updates.getScheduledTime());
        }
        if (updates.getDurationMinutes() != null && updates.getDurationMinutes() > 0) {
            liveClass.setDurationMinutes(updates.getDurationMinutes());
        }
        if (updates.getMeetingLink() != null && !updates.getMeetingLink().isBlank()) {
            liveClass.setMeetingLink(updates.getMeetingLink().trim());
        }
        if (updates.getAllowRecording() != null) {
            liveClass.setAllowRecording(updates.getAllowRecording());
        }

        return liveRepo.save(liveClass);
    }

    public LiveClass startMeeting(Long id) {
        LiveClass liveClass = getById(id);

        if (liveClass.getStatus() == LiveClassStatus.COMPLETED || liveClass.getStatus() == LiveClassStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completed or cancelled class cannot be started");
        }

        if (liveClass.getScheduledTime() == null) {
            liveClass.setScheduledTime(LocalDateTime.now());
        }
        if (liveClass.getDurationMinutes() == null || liveClass.getDurationMinutes() < 1) {
            liveClass.setDurationMinutes(60);
        }
        if (liveClass.getAllowRecording() == null) {
            liveClass.setAllowRecording(Boolean.FALSE);
        }
        ensureRoomId(liveClass);

        liveClass.setStatus(LiveClassStatus.ONGOING);
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_STARTED", saved.getId());
        return saved;
    }

    public LiveClass endMeeting(Long id) {
        LiveClass liveClass = getById(id);

        if (liveClass.getStatus() != LiveClassStatus.ONGOING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only live class can be ended");
        }

        liveClass.setStatus(LiveClassStatus.COMPLETED);
        LiveClass saved = liveRepo.save(liveClass);
        AttendanceReportResponse report = attendanceService.finalizeAttendanceForClass(saved.getId(), LocalDateTime.now());
        saved.setTotalAttended((int) report.getPresent());
        long totalStudents = Math.max(1L, report.getTotalStudents());
        BigDecimal percentage = BigDecimal.valueOf(report.getPresent())
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalStudents), 2, java.math.RoundingMode.HALF_UP);
        saved.setAttendancePercentage(percentage);
        saved = liveRepo.save(saved);
        eventPublisher.publish("CLASS_ENDED", saved.getId());
        return saved;
    }

    public void deleteScheduledLiveClass(Long id) {
        LiveClass liveClass = getById(id);

        if (liveClass.getStatus() != LiveClassStatus.UPCOMING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only non-live UPCOMING class can be deleted");
        }

        liveRepo.delete(liveClass);
        eventPublisher.publish("CLASS_DELETED", id);
    }

    public AttendanceReportResponse getAttendanceReport(Long liveClassId) {
        getById(liveClassId);
        return attendanceService.buildAttendanceReport(liveClassId);
    }

    public AttendanceReportResponse getAttendanceReportByCourse(Long courseId) {
        List<LiveClass> classes = liveRepo.findByCourseId(courseId);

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
            AttendanceReportResponse report = attendanceService.buildAttendanceReport(liveClass.getId());
            totalStudents += report.getTotalStudents();
            totalPresent += report.getPresent();
            totalLeft += report.getLeft();
            totalAbsent += report.getAbsent();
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
        return liveRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Live class not found"));
    }

    public List<LiveClass> getAll() {
        return liveRepo.findAll();
    }

    public List<LiveClass> getUpcoming() {
        return liveRepo.findByStatus(LiveClassStatus.UPCOMING);
    }

    public List<LiveClass> getOngoing() {
        return liveRepo.findByStatus(LiveClassStatus.ONGOING);
    }

    public List<LiveClass> getCompleted() {
        return liveRepo.findByStatus(LiveClassStatus.COMPLETED);
    }

    private void ensureRoomId(LiveClass liveClass) {
        if (liveClass.getMeetingLink() == null || liveClass.getMeetingLink().isBlank()) {
            liveClass.setMeetingLink(RoomIdGenerator.generate());
        }
    }

    private void validateCreatePayload(LiveClass liveClass, boolean instant) {
        if (liveClass.getTeacherId() == null || liveClass.getTeacherId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Teacher ID is required");
        }
        if (liveClass.getCourseId() != null && liveClass.getCourseId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course ID must be a positive number");
        }
        if (liveClass.getSubjectId() != null && liveClass.getSubjectId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subject ID must be a positive number");
        }
        if (!instant && liveClass.getScheduledTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Scheduled time required");
        }
        if (liveClass.getDurationMinutes() != null && liveClass.getDurationMinutes() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duration must be greater than zero");
        }
        if (liveClass.getTitle() == null || liveClass.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
    }

    private void ensureCourseAndSubject(LiveClass liveClass) {
        if (liveClass.getCourseId() != null && liveClass.getSubjectId() != null) {
            return;
        }

        Long teacherId = liveClass.getTeacherId();
        if (teacherId == null || teacherId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Teacher ID is required");
        }

        LiveClass fallback = liveRepo.findTopByTeacherIdOrderByScheduledTimeDesc(teacherId)
                .orElse(null);

        if (liveClass.getCourseId() == null) {
            if (fallback == null || fallback.getCourseId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Course ID is required");
            }
            liveClass.setCourseId(fallback.getCourseId());
        }

        if (liveClass.getSubjectId() == null) {
            if (fallback == null || fallback.getSubjectId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Subject ID is required");
            }
            liveClass.setSubjectId(fallback.getSubjectId());
        }
    }
}

