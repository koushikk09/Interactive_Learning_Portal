import { Exam } from "./exam";
import { Subject } from "./subject";
import { CourseType } from "./course-type";

export interface Course {
  id: number;
  title: string;
  description: string;
  thumbnailUrl: string | null;
  price: number;
  validityDays: number;

  exam: { id: number; name: string } | null;
  subject: { id: number; name: string } | null;
  courseType: { id: number; name: string };

  teacherId: number;
  isActive: boolean;
  enrollmentCount: number;
}