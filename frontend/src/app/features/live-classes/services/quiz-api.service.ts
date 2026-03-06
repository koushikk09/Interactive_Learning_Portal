import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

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

interface CreateQuizPayload {
  classId: number;
  teacherId: number;
  title: string;
  durationMinutes: number;
  totalMarks?: number;
}

interface AddQuestionPayload {
  questionText: string;
  questionType: string;
  marks: number;
  options: { optionText: string; isCorrect: boolean }[];
}

@Injectable({ providedIn: 'root' })
export class QuizApiService {
  private readonly apiBase = 'http://localhost:8080/api';

  constructor(private readonly http: HttpClient) {}

  createQuiz(payload: CreateQuizPayload): Observable<Quiz> {
    return this.http.post<Quiz>(`${this.apiBase}/teacher/quizzes`, {
      ...payload,
      totalMarks: payload.totalMarks ?? 0,
    });
  }

  addQuestion(quizId: number, payload: AddQuestionPayload): Observable<unknown> {
    return this.http.post(`${this.apiBase}/teacher/quizzes/${quizId}/questions`, payload);
  }

  getTeacherQuestions(quizId: number): Observable<Question[]> {
    return this.http.get<Question[]>(`${this.apiBase}/teacher/quizzes/${quizId}/questions`);
  }

  markLiveClassEnded(quizId: number): Observable<string> {
    return this.http.put(`${this.apiBase}/teacher/quizzes/${quizId}/live-class-ended`, null, {
      responseType: 'text',
    });
  }

  activateQuiz(quizId: number): Observable<string> {
    return this.http.put(`${this.apiBase}/teacher/quizzes/${quizId}/activate`, null, {
      responseType: 'text',
    });
  }

  getQuizzesByClass(classId: number): Observable<Quiz[]> {
    return this.http.get<Quiz[]>(`${this.apiBase}/student/quizzes`, { params: { classId } });
  }

  getQuestions(quizId: number): Observable<Question[]> {
    return this.http.get<Question[]>(`${this.apiBase}/student/quizzes/${quizId}/questions`);
  }

  startQuiz(quizId: number, studentId: number): Observable<QuizAttempt> {
    return this.http.post<QuizAttempt>(`${this.apiBase}/student/quizzes/${quizId}/start`, null, {
      params: { studentId },
    });
  }

  submitQuiz(
    attemptId: number,
    answers: { questionId: number; selectedOptionId: number }[],
  ): Observable<QuizResult> {
    return this.http.post<QuizResult>(`${this.apiBase}/student/quizzes/${attemptId}/submit`, { answers });
  }
}
