/**
 * Author: Renikunta Shivani
 * Description: Defines quiz-related models used by the teacher and student live class quiz features.
 */
// Main quiz summary returned while listing quizzes for a live class.
export interface Quiz {
  quizId: number;
  classId?: number;
  teacherId?: number;
  title: string;
  totalMarks: number;
  durationMinutes: number;
  active: boolean;
}

// Single answer option shown for a quiz question.
export interface QuestionOption {
  optionId: number;
  optionText: string;
}

// Quiz question model used in both teacher and student quiz screens.
export interface Question {
  questionId: number;
  questionText: string;
  questionType: string;
  marks: number;
  options: QuestionOption[];
}

// Quiz attempt details created when a student starts a quiz.
export interface QuizAttempt {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string | null;
  startedAt: string;
}

// Final quiz result returned after the student submits answers.
export interface QuizResult {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string;
}
