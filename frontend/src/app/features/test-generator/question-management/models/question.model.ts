import { QuestionOption } from './question-option.model';

//Enums

export type QuestionType = 'MCQ' | 'MSQ' | 'BOOLEAN' | 'NUMERICAL';

export type DifficultyLevel = 'Easy' | 'Medium' | 'Hard';

export type SolutionType = 'TEXT' | 'FILE';

/* ---------- Base Question ---------- */

export interface BaseQuestion {
  courseName: string;
  subjectName: string;
  chapterName: string;
  topicName: string;
   questionText: string;
  marks: number;
  difficulty: DifficultyLevel;
  questionType: QuestionType;
  hint?: string;
 // solutionType?: SolutionType;
 // solutionText?: string;
 // solutionFileUrl?: string; 
}



// MCQ & MSQ
export interface OptionBasedQuestion extends BaseQuestion {
  options: QuestionOption[];
}

// Boolean
export interface BooleanQuestion extends BaseQuestion {
  correctAnswer: boolean;
}

// Numerical (range based)
export interface NumericalQuestion extends BaseQuestion {
  minAnswer: number;
  maxAnswer: number;
}

/* ---------- Final Union Type ---------- */

export type Question =
    OptionBasedQuestion
  | BooleanQuestion
  | NumericalQuestion;