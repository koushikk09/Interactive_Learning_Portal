/**
 * @author srujana
 * @purpose Student Enrollments Response model
 * Matches GET /api/analytics/student/enrollments response
 */

export interface StudentEnrollmentsResponse {
  studentId: number;
  studentName: string;
  courses: CourseEnrollmentDTO[];
  defaultCourseId: number;
}

export interface CourseEnrollmentDTO {
  courseId: number;
  courseName: string;
  examId: number;
  examName: string;
}
