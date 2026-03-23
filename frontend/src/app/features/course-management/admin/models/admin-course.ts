export interface Course {
  id: number;
  title: string;
  description?: string | null;
  thumbnailUrl?: string | null;
  price?: number | null;
  validityDays?: number | null;
  examId?: number | null;
  subjectId?: number | null;
  courseTypeId?: number | null;
  createdBy?: number | null;
  isActive?: boolean | null;
  enrollmentCount?: number | null;

  // UI helper fields
  examName?: string;
  subjectName?: string;
}

export interface CourseType {
  id: number;
  name: string;
}