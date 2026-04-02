export interface Course {
  id: number;
  title: string;
  description?: string | null;
  thumbnailUrl?: string | null;  
  price: number;
  validityDays: number;
  examId: number;
  subjectId: number;
  courseTypeId: number;
  createdBy: number;
  isActive: boolean;
  enrollmentCount: number;
  teacherId: number;
}