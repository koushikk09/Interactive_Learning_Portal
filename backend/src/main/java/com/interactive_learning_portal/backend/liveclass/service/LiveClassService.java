package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.realtime.LiveClassEventPublisher;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.util.RoomIdGenerator;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
    @PersistenceContext
    private EntityManager entityManager;

    public LiveClassService(LiveClassRepository liveRepo,
                            LiveClassEventPublisher eventPublisher,
                            AttendanceService attendanceService) {
        this.liveRepo = liveRepo;
        this.eventPublisher = eventPublisher;
        this.attendanceService = attendanceService;
    }

    public LiveClass createInstantMeeting(LiveClass liveClass) {
        normalizeInstantFields(liveClass);
        validateCreatePayload(liveClass, true);
        resolveReferences(liveClass);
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
        resolveReferences(liveClass);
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
        LiveClass saved = liveRepo.save(liveClass);
        eventPublisher.publish("CLASS_CREATED", saved.getId());
        return saved;
    }

    public LiveClass updateMeeting(Long id, LiveClass updates) {
        LiveClass liveClass = getById(id);

        if (!isScheduled(liveClass.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only scheduled class can be updated");
        }

        if (updates.getCourseId() != null) {
            if (updates.getCourseId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course ID must be a positive number");
            }
            liveClass.setCourse(resolveCourse(updates.getCourseId()));
        }
        if (updates.getSubjectId() != null) {
            if (updates.getSubjectId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subject ID must be a positive number");
            }
            liveClass.setSubject(resolveSubject(updates.getSubjectId()));
        }
        if (updates.getTeacherId() != null) {
            if (updates.getTeacherId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Teacher ID must be a positive number");
            }
            liveClass.setTeacher(resolveTeacher(resolveTeacherId(updates.getTeacherId())));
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

        if (!isScheduled(liveClass.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only scheduled class can be deleted");
        }

        liveRepo.delete(liveClass);
        eventPublisher.publish("CLASS_DELETED", id);
    }

    public AttendanceReportResponse getAttendanceReport(Long liveClassId) {
        getById(liveClassId);
        return attendanceService.buildAttendanceReport(liveClassId);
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
        List<LiveClass> upcoming = liveRepo.findByStatus(LiveClassStatus.UPCOMING);
        return upcoming;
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
        if (instant) {
            // For instant classes we derive subject/topic from title in normalizeInstantFields.
            // So we only require a non-empty title (validated below).
        } else {
            if (liveClass.getCourseId() == null || liveClass.getCourseId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course ID is required");
            }
            if (liveClass.getSubjectId() == null || liveClass.getSubjectId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subject ID is required");
            }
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

    private boolean isScheduled(LiveClassStatus status) {
        return status == LiveClassStatus.UPCOMING;
    }

    private void resolveReferences(LiveClass liveClass) {
        if (liveClass.getSubjectId() == null || liveClass.getSubjectId() <= 0) {
            Long subjectId = resolveSubjectIdByName(liveClass.getSubjectName());
            liveClass.setSubjectId(subjectId);
        }

        if (liveClass.getCourseId() == null || liveClass.getCourseId() <= 0) {
            Long courseId = resolveCourseIdBySubjectId(liveClass.getSubjectId());
            liveClass.setCourseId(courseId);
        }

        assertCourseExists(liveClass.getCourseId());
        assertSubjectExists(liveClass.getSubjectId());
        Long teacherId = resolveTeacherId(liveClass.getTeacherId());
        liveClass.setCourse(resolveCourse(liveClass.getCourseId()));
        liveClass.setSubject(resolveSubject(liveClass.getSubjectId()));
        liveClass.setTeacher(resolveTeacher(teacherId));
    }

    private void normalizeInstantFields(LiveClass liveClass) {
        if (liveClass == null) {
            return;
        }

        String title = liveClass.getTitle() != null ? liveClass.getTitle().trim() : "";
        boolean hasSubjectName = liveClass.getSubjectName() != null && !liveClass.getSubjectName().isBlank();
        boolean hasTopic = liveClass.getTopic() != null && !liveClass.getTopic().isBlank();

        if ((!hasSubjectName || !hasTopic) && !title.isBlank()) {
            String subjectName = null;
            String topic = null;

            int dashIndex = title.indexOf(" - ");
            if (dashIndex > 0) {
                subjectName = title.substring(0, dashIndex).trim();
                topic = title.substring(dashIndex + 3).trim();
            } else {
                int colonIndex = title.indexOf(":");
                if (colonIndex > 0) {
                    subjectName = title.substring(0, colonIndex).trim();
                    topic = title.substring(colonIndex + 1).trim();
                }
            }

            if (!hasSubjectName) {
                liveClass.setSubjectName(subjectName != null && !subjectName.isBlank() ? subjectName : title);
            }
            if (!hasTopic) {
                liveClass.setTopic(topic != null && !topic.isBlank() ? topic : title);
            }
        }

        if ((liveClass.getTitle() == null || liveClass.getTitle().isBlank())
                && liveClass.getSubjectName() != null && !liveClass.getSubjectName().isBlank()) {
            String base = liveClass.getSubjectName().trim();
            String topic = liveClass.getTopic() != null ? liveClass.getTopic().trim() : "";
            liveClass.setTitle(topic.isBlank() ? base : base + " - " + topic);
        }
    }

    private Course resolveCourse(Long courseId) {
        try {
            return entityManager.getReference(Course.class, courseId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found", ex);
        }
    }

    private Subject resolveSubject(Long subjectId) {
        try {
            return entityManager.getReference(Subject.class, subjectId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found", ex);
        }
    }

    private Teacher resolveTeacher(Long teacherId) {
        try {
            return entityManager.getReference(Teacher.class, teacherId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher not found", ex);
        }
    }

    private void assertCourseExists(Long courseId) {
        Long count = ((Number) entityManager.createNativeQuery(
                        "select count(*) from courses c where c.id = ?1 and (c.is_deleted = 0 or c.is_deleted is null)")
                .setParameter(1, courseId)
                .getSingleResult()).longValue();
        if (count == 0L) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
    }

    private void assertSubjectExists(Long subjectId) {
        Long count = ((Number) entityManager.createNativeQuery(
                        "select count(*) from subject s where s.subject_id = ?1")
                .setParameter(1, subjectId)
                .getSingleResult()).longValue();
        if (count == 0L) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found");
        }
    }

    private Long resolveSubjectIdByName(String subjectName) {
        if (subjectName == null || subjectName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subject is required");
        }
        List<?> rows = entityManager.createNativeQuery(
                        "select s.subject_id from subject s where lower(s.subject_name) = lower(?1) order by s.subject_id limit 1")
                .setParameter(1, subjectName.trim())
                .getResultList();
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found");
        }
        return ((Number) rows.get(0)).longValue();
    }

    private Long resolveCourseIdBySubjectId(Long subjectId) {
        List<?> rows = entityManager.createNativeQuery(
                        "select c.id from courses c where c.subject_id = ?1 and (c.is_deleted = 0 or c.is_deleted is null) order by c.id limit 1")
                .setParameter(1, subjectId)
                .getResultList();
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found for subject");
        }
        return ((Number) rows.get(0)).longValue();
    }

    private Long resolveTeacherId(Long inputId) {
        List<?> rows = entityManager.createNativeQuery(
                        "select t.id from teachers t where t.id = ?1")
                .setParameter(1, inputId)
                .getResultList();
        if (!rows.isEmpty()) {
            return ((Number) rows.get(0)).longValue();
        }

        rows = entityManager.createNativeQuery(
                        "select t.id from teachers t where t.user_id = ?1")
                .setParameter(1, inputId)
                .getResultList();
        if (!rows.isEmpty()) {
            return ((Number) rows.get(0)).longValue();
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher not found");
    }
}

