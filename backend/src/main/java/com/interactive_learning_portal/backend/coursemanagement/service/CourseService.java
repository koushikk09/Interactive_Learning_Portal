package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.TeacherResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.CourseType;
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseTypeRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.payment.entity.StudentPurchase;
import org.springframework.stereotype.Service;
import com.interactive_learning_portal.backend.authnotes.enums.VerificationStatus;
import com.interactive_learning_portal.backend.payment.repository.StudentPurchaseRepository;
import java.time.LocalDateTime;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final CourseTypeRepository courseTypeRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentPurchaseRepository studentPurchaseRepository;

    public CourseService(CourseRepository courseRepository,
                         SubjectRepository subjectRepository,
                         ExamRepository examRepository,
                         CourseTypeRepository courseTypeRepository,
                         UserRepository userRepository,TeacherRepository teacherRepository,
                         StudentPurchaseRepository studentPurchaseRepository) {

        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.examRepository = examRepository;
        this.courseTypeRepository = courseTypeRepository;
        this.userRepository=userRepository;
        this.teacherRepository=teacherRepository;
        this.studentPurchaseRepository=studentPurchaseRepository;
    }
    public List<TeacherResponseDTO> getAllTeachers() {

        return teacherRepository
                .findByVerificationStatus(VerificationStatus.APPROVED)
                .stream()
                .map(teacher -> {
                    TeacherResponseDTO dto = new TeacherResponseDTO();

                    dto.setId(teacher.getId());
                    dto.setUserId(teacher.getUser().getId());
                    dto.setEmail(teacher.getUser().getEmail());
                    dto.setQualification(teacher.getQualification());
                    dto.setSubjects(teacher.getSubjects()
                            .stream().map(subject->subject.getName()).toList());
                    dto.setFullName(teacher.getUser().getFullName());
                    dto.setExperienceYears(teacher.getExperienceYears());
                    dto.setVerificationStatus(teacher.getVerificationStatus().name());

                    return dto;
                })
                .toList();
    }

    public CourseResponseDTO createCourse(CourseRequestDTO request) {

        Course course = new Course();

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setThumbnailUrl(request.getThumbnailUrl());
        course.setPrice(request.getPrice());
        course.setValidityDays(request.getValidityDays());

        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        CourseType courseType = courseTypeRepository.findById(request.getCourseTypeId())
                .orElseThrow(() -> new RuntimeException("CourseType not found"));

        course.setExam(exam);
        course.setSubject(subject);
        course.setCourseType(courseType);

        User user = userRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("User not found"));

        course.setCreatedBy(user);

        course.setCreatedAt(LocalDateTime.now());
        course.setUpdatedAt(LocalDateTime.now());
        course.setIsActive(false);
        course.setEnrollmentCount(0);
        if (request.getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));
            course.setTeacher(teacher);
        } else {
            course.setTeacher(null); // for combo courses
        }

        return mapToResponse(courseRepository.save(course));
    }

    public CourseResponseDTO updateCourse(Long id, CourseRequestDTO request) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Prevent updating deleted course
        if (Boolean.TRUE.equals(course.getIsDeleted())) {
            throw new RuntimeException("Cannot update a deleted course");
        }

        // ===== Basic Fields =====

        if (request.getTitle() != null) {
            course.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            course.setDescription(request.getDescription());
        }

        if (request.getThumbnailUrl() != null) {
            course.setThumbnailUrl(request.getThumbnailUrl());
        }

        if (request.getPrice() != null) {
            course.setPrice(request.getPrice());
        }

        if (request.getValidityDays() != null) {
            course.setValidityDays(request.getValidityDays());
        }

        if (request.getIsActive() != null) {
            course.setIsActive(request.getIsActive());
        }

        // ===== Relationships =====

        if (request.getExamId() != null) {
            Exam exam = examRepository.findById(request.getExamId())
                    .orElseThrow(() -> new RuntimeException("Exam not found"));
            course.setExam(exam);
        }

        if (request.getSubjectId() != null) {
            Subject subject = subjectRepository.findById(request.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Subject not found"));
            course.setSubject(subject);
        }

        if (request.getCourseTypeId() != null) {
            CourseType courseType = courseTypeRepository.findById(request.getCourseTypeId())
                    .orElseThrow(() -> new RuntimeException("Course type not found"));
            course.setCourseType(courseType);
        }

        if (request.getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));
            course.setTeacher(teacher);
        }

        course.setUpdatedAt(java.time.LocalDateTime.now());

        Course updatedCourse = courseRepository.save(course);

        return mapToResponse(updatedCourse);
    }



    public List<CourseResponseDTO> getCoursesBySubject(Long subjectId) {

        return courseRepository.findBySubjectId(subjectId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<CourseResponseDTO> getCoursesByType(Long typeId) {

        return courseRepository.findByCourseTypeId(typeId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    private CourseResponseDTO mapToResponse(Course course) {
        CourseResponseDTO dto = new CourseResponseDTO();

        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setThumbnailUrl(course.getThumbnailUrl());
        dto.setPrice(course.getPrice());
        dto.setValidityDays(course.getValidityDays());
        dto.setIsActive(Boolean.TRUE.equals(course.getIsActive()));
        dto.setEnrollmentCount(course.getEnrollmentCount());

        // IDs (keep as before)
        dto.setExamId(course.getExam() != null ? course.getExam().getId() : null);
        dto.setSubjectId(course.getSubject() != null ? course.getSubject().getId() : null);
        dto.setCourseTypeId(course.getCourseType() != null ? course.getCourseType().getId() : null);
        dto.setCreatedBy(course.getCreatedBy() != null ? course.getCreatedBy().getId() : null);
        dto.setTeacherId(course.getTeacher() != null ? course.getTeacher().getId() : null);

        // Names (new)
        dto.setExamName(course.getExam() != null ? course.getExam().getName() : null);
        dto.setSubjectName(course.getSubject() != null ? course.getSubject().getName() : null);
        dto.setCourseTypeName(course.getCourseType() != null ? course.getCourseType().getName() : null);
        dto.setTeacherName(course.getTeacher() != null && course.getTeacher().getUser() != null
                ? course.getTeacher().getUser().getFullName() : null);

        return dto;
    }


    public List<CourseResponseDTO> getCoursesByExamAndCourseType(Long examId, Long courseTypeId) {
        return courseRepository.findByExamIdAndCourseTypeId(examId, courseTypeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public void deleteCourse(Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        if (course.getIsDeleted()) {
            throw new RuntimeException("Course already deleted");
        }

        course.setIsDeleted(true);
        course.setIsActive(false); // optional but recommended
        course.setUpdatedAt(LocalDateTime.now());

        courseRepository.save(course);
    }
    public List<CourseResponseDTO> getCoursesByTeacher(Long teacherId) {

        List<Course> courses = courseRepository.findByTeacherId(teacherId);

        return courses.stream()
                .map(this::mapToResponse)
                .toList();
    }
    public List<CourseResponseDTO> getCoursesByExam(Long examId) {

        return courseRepository.findByExamId(examId)
                .stream()
                .map(this::mapToResponse)  // you already have this method
                .toList();
    }
    public List<CourseResponseDTO> getMyCourses(Long studentId) {

        List<StudentPurchase> purchases =
                studentPurchaseRepository.findActivePurchasesWithCourse(studentId);

        return purchases.stream()
                .map(StudentPurchase::getCourse)
                .map(this::mapToResponse)   // reuse your existing method
                .toList();
    }
}