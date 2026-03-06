// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './liveclass.tokens';
import {
  QuestionResponse,
  QuizAttempt,
  QuizResponse,
  QuizResultResponse,
  SubmitQuizRequest
} from '../models/live-class.models';

@Injectable({ providedIn: 'root' })
export class StudentQuizApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);
  private readonly endpoint = `${this.baseUrl}/api/student/quizzes`;

  getActiveByClass(classId: number): Observable<QuizResponse[]> {
    const params = new HttpParams().set('classId', classId);
    return this.http.get<QuizResponse[]>(this.endpoint, { params });
  }

  getQuestions(quizId: number): Observable<QuestionResponse[]> {
    return this.http.get<QuestionResponse[]>(`${this.endpoint}/${quizId}/questions`);
  }

  startQuiz(quizId: number, studentId: number): Observable<QuizAttempt> {
    const params = new HttpParams().set('studentId', studentId);
    return this.http.post<QuizAttempt>(`${this.endpoint}/${quizId}/start`, {}, { params });
  }

  submitQuiz(attemptId: number, request: SubmitQuizRequest): Observable<QuizResultResponse> {
    return this.http.post<QuizResultResponse>(`${this.endpoint}/${attemptId}/submit`, request);
  }
}

