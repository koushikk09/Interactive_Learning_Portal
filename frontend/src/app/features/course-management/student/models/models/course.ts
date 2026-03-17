import { Exam } from "./exam";
import { Subject } from "./subject";
import { CourseType } from "./course-type";

export interface Course {

  id: number;
  title: string;

  exam: Exam;

  subject: Subject;

  courseType: CourseType;

  enrollmentCount: number;

  createdAt: string;

  updatedAt: string;

}