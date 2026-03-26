import { Exam } from "./exam";
import { Subject } from "./subject";
import { CourseType } from "./course-type";
import { Chapter } from "./chapter";
import { Topic } from "./topic";

export interface Course {
  id: number;
  title: string;
  description: string;
  thumbnailUrl: string;
  price: number;
  validityDays: number;
  isActive: boolean;
  enrollmentCount: number;

  exam: Exam | null;
  subject: Subject | null;     // single subject
  subjects: Subject[];  // multiple subjects (optional)

  courseType: CourseType;
}