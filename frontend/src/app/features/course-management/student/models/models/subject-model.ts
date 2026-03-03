export interface Subject {
  id: number;
  name: string;
  description: string;
  iconUrl: string;
  displayOrder: number;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  courseId: number;
  chapters: any[];
}