export interface Subject {
  id: number;
  name: string;
  description: string;
  iconUrl?: string | null;
  displayOrder?: number | null;
  isActive?: boolean;

  courseId?: number | null;
  courseName?: string | null;

  createdAt?: string;
}