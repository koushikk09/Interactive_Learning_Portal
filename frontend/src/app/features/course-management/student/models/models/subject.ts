import { Chapter } from './chapter';
import { Exam } from './exam';

export interface Subject {
  id: number;
  name: string;
  description: string;

  exam: Exam;
  course: string;

  chapters: Chapter[];   // ✅ HERE
}