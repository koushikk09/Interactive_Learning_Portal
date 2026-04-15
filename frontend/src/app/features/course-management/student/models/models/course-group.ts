export interface CourseGroup {
  examId: number;
  subjectId: number;
  courses: { courseTypeId: number }[];
}