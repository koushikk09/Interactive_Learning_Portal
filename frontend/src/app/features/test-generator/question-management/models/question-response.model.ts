import { OptionResponse } from './option-response.model';

export interface QuestionResponse {
   
  questionId: number;
  createdBy?: number;
  questionText: string;
  courseName: string;
  examName?:string;
  subjectName: string;
  chapterName: string;
  topicName: string;
  difficulty: 'EASY' | 'MEDIUM' | 'HARD';
  questionType: 'MCQ' | 'NUMERICAL' | 'THEORY'|'MSQ'|'BOOLEAN';
  marks: number;
  hint: string | null;
  status: string | null;
  imageUrl?: string;
  options: OptionResponse[];
  numericalMin?: number;         
  numericalMax?: number;     
}
