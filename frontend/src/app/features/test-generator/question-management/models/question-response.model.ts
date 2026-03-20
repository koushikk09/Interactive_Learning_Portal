import { OptionResponse } from './option-response.model';

export interface QuestionResponse {
   
  questionNumber: number;
  questionText: string;
  courseName: string;
  subjectName: string;
  chapterName: string;
  topicName: string;
  difficulty: 'EASY' | 'MEDIUM' | 'HARD';
  questionType: 'MCQ' | 'NUMERICAL' | 'THEORY'|'MSQ';
  marks: number;
  hint: string | null;
  status: string | null;
  imageUrl?: string;
  options: OptionResponse[];
  minAnswer?: number;         
  maxAnswer?: number;     
}