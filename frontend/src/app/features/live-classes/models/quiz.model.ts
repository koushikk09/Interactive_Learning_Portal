export interface Quiz {
  quizId: number;
  classId?: number;
  teacherId?: number;
  title: string;
  totalMarks: number;
  durationMinutes: number;
  active: boolean;
}

export interface QuestionOption {
  optionId: number;
  optionText: string;
}

export interface Question {
  questionId: number;
  questionText: string;
  questionType: string;
  marks: number;
  options: QuestionOption[];
}

export interface QuizAttempt {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string | null;
  startedAt: string;
}

export interface QuizResult {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string;
}
