export interface CreateCourseData {
  title: string;
  description: string;
  thumbnailUrl?: string;
  examId: number;
  courseTypeId: number;
  price?: number;
  validityDays?: number;

  subject?: {
    name: string;
    displayOrder?: number;
  };

  teachers: any[];

  // ✅ NEW FIELD
  isActive?: number; // 0 = inactive
}