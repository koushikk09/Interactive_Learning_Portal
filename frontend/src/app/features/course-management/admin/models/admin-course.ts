export interface Course {
  id: number;
  title: string;
  description?: string | null;
  thumbnailUrl?: string | null;
  price?: number ;
  validityDays?: number;
  examId: number ;
  subjectId?: number ;
  courseTypeId?: number ;
  createdBy?: number | null;
  isActive?: boolean | null;
  enrollmentCount?: number | null;
  teacherId?: number;

  // UI helper fields
  examName?: string;
  subjectName?: string;
  teacherName?: string;
}

export interface CourseType {
  id: number;
  name: string;
}

export interface Teacher {
  id: number;
  fullName: string;
}
