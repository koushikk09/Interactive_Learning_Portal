// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './liveclass.tokens';
import {
  AddQuestionRequest,
  CreateQuizRequest,
  QuestionResponse,
  Quiz,
  QuizQuestion
} from '../models/live-class.models';

@Injectable({ providedIn: 'root' })
export class TeacherQuizApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);
  private readonly endpoint = `${this.baseUrl}/api/teacher/quizzes`;

  createQuiz(request: CreateQuizRequest): Observable<Quiz> {
    return this.http.post<Quiz>(this.endpoint, request);
  }

  addQuestion(quizId: number, request: AddQuestionRequest): Observable<QuizQuestion> {
    return this.http.post<QuizQuestion>(`${this.endpoint}/${quizId}/questions`, request);
  }

  getQuestions(quizId: number): Observable<QuestionResponse[]> {
    return this.http.get<QuestionResponse[]>(`${this.endpoint}/${quizId}/questions`);
  }

  markLiveClassEnded(quizId: number): Observable<string> {
    return this.http.put(`${this.endpoint}/${quizId}/live-class-ended`, {}, { responseType: 'text' });
  }

  activateQuiz(quizId: number): Observable<string> {
    return this.http.put(`${this.endpoint}/${quizId}/activate`, {}, { responseType: 'text' });
  }
}

