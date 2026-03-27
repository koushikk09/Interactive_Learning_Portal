/**
 * Author: Renikunta Shivani
 * Description: Handles quiz API calls used by the teacher and student live class quiz screens.
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// Main quiz model used in quiz listing and status screens.
export interface Quiz {
  quizId: number;
  classId?: number;
  teacherId?: number;
  title: string;
  totalMarks: number;
  durationMinutes: number;
  active: boolean;
}

// Single option shown under a quiz question.
export interface QuestionOption {
  optionId: number;
  optionText: string;
}

// Quiz question model used in teacher authoring and student answering screens.
export interface Question {
  questionId: number;
  questionText: string;
  questionType: string;
  marks: number;
  options: QuestionOption[];
}

// Attempt record created when a student starts a quiz.
export interface QuizAttempt {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string | null;
  startedAt: string;
}

// Result returned after a student submits quiz answers.
export interface QuizResult {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string;
}

// Request body used while creating a new quiz.
interface CreateQuizPayload {
  classId: number;
  teacherId: number;
  title: string;
  durationMinutes: number;
  totalMarks?: number;
}

// Request body used when the teacher adds a new question.
interface AddQuestionPayload {
  questionText: string;
  questionType: string;
  marks: number;
  options: { optionText: string; isCorrect: boolean }[];
}

@Injectable({ providedIn: 'root' })
export class QuizService {
  private readonly apiBase = 'http://localhost:8080/api';

  /**
   * Purpose: Creates the service with the HTTP dependency used for quiz requests.
   * Inputs: http - Angular HTTP client.
   * Output: Does not return a value.
   */
  constructor(private readonly http: HttpClient) {}

  /**
   * Purpose: Creates a new quiz for a live class.
   * Inputs: payload - Quiz creation details.
   * Output: Returns an observable with the created quiz.
   */
  createQuiz(payload: CreateQuizPayload): Observable<Quiz> {
    return this.http.post<Quiz>(`${this.apiBase}/teacher/quizzes`, {
      ...payload,
      // Send a default total marks value when the UI has not filled it yet.
      totalMarks: payload.totalMarks ?? 0,
    });
  }

  /**
   * Purpose: Adds a question to an existing quiz.
   * Inputs: quizId - Quiz id, payload - Question details.
   * Output: Returns an observable with the backend response.
   */
  addQuestion(quizId: number, payload: AddQuestionPayload): Observable<unknown> {
    return this.http.post(`${this.apiBase}/teacher/quizzes/${quizId}/questions`, payload);
  }

  /**
   * Purpose: Loads teacher-facing questions for a quiz.
   * Inputs: quizId - Quiz id.
   * Output: Returns an observable with quiz questions.
   */
  getTeacherQuestions(quizId: number): Observable<Question[]> {
    return this.http.get<Question[]>(`${this.apiBase}/teacher/quizzes/${quizId}/questions`);
  }

  /**
   * Purpose: Marks the related live class as ended before quiz activation.
   * Inputs: quizId - Quiz id.
   * Output: Returns an observable with the backend response text.
   */
  markLiveClassEnded(quizId: number): Observable<string> {
    return this.http.put(`${this.apiBase}/teacher/quizzes/${quizId}/live-class-ended`, null, {
      responseType: 'text',
    });
  }

  /**
   * Purpose: Activates a quiz so students can attempt it.
   * Inputs: quizId - Quiz id.
   * Output: Returns an observable with the backend response text.
   */
  activateQuiz(quizId: number): Observable<string> {
    return this.http.put(`${this.apiBase}/teacher/quizzes/${quizId}/activate`, null, {
      responseType: 'text',
    });
  }

  /**
   * Purpose: Loads quizzes available for a live class.
   * Inputs: classId - Live class id.
   * Output: Returns an observable with quiz records.
   */
  getQuizzesByClass(classId: number): Observable<Quiz[]> {
    return this.http.get<Quiz[]>(`${this.apiBase}/student/quizzes`, { params: { classId } });
  }

  /**
   * Purpose: Loads student-facing questions for a quiz.
   * Inputs: quizId - Quiz id.
   * Output: Returns an observable with quiz questions.
   */
  getQuestions(quizId: number): Observable<Question[]> {
    return this.http.get<Question[]>(`${this.apiBase}/student/quizzes/${quizId}/questions`);
  }

  /**
   * Purpose: Starts a quiz attempt for a student.
   * Inputs: quizId - Quiz id, studentId - Student id.
   * Output: Returns an observable with the created attempt record.
   */
  startQuiz(quizId: number, studentId?: number): Observable<QuizAttempt> {
    const params: Record<string, string | number> = {};
    if (studentId && studentId > 0) {
      params['studentId'] = studentId;
    }
    return this.http.post<QuizAttempt>(`${this.apiBase}/student/quizzes/${quizId}/start`, null, { params });
  }

  /**
   * Purpose: Submits the student's selected answers for scoring.
   * Inputs: attemptId - Quiz attempt id, answers - Selected answer list.
   * Output: Returns an observable with the final quiz result.
   */
  submitQuiz(
    attemptId: number,
    answers: { questionId: number; selectedOptionId: number }[],
  ): Observable<QuizResult> {
    return this.http.post<QuizResult>(`${this.apiBase}/student/quizzes/${attemptId}/submit`, { answers });
  }
}
