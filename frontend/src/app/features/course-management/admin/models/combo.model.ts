export interface CreateComboPayload {
  title: string;
  description: string;
  thumbnailUrl: string;
  price: number;
  validityDays: number;
  examId: number;
  courseTypeId: number; // always 4
  teacherId: number;
  isActive: boolean;
  includedCourseIds: number[];
}