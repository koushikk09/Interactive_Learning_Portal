// teacher-doubt.ts
// FIXES:
//   1. getResponsesByDoubt URL: was /api/responses/doubt/:id → must be /api/doubts/responses/doubt/:id
//   2. createResponse URL: was /api/responses → must be /api/doubts/responses

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Doubt } from '../models/doubt';
import { ResponseModel } from '../models/response';
import { ApiResponse } from '../models/api-response';

@Injectable({
  providedIn: 'root',
})
export class TeacherDoubt {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // Get doubts by subject (with optional status filter)
  getDoubtsBySubject(subjectId: number, status: string = 'ALL'): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.baseUrl}/doubts/subject/${subjectId}?status=${status}`
      )
      .pipe(map(res => res.data));
  }

  // Get single doubt details (also marks all responses as read server-side)
  getDoubtById(doubtId: number): Observable<Doubt> {
    return this.http
      .get<ApiResponse<Doubt>>(`${this.baseUrl}/doubts/${doubtId}`)
      .pipe(map(res => res.data));
  }

  // ✅ FIXED: was /api/responses/doubt/:id → /api/doubts/responses/doubt/:id
  getResponsesByDoubt(doubtId: number): Observable<ResponseModel[]> {
    return this.http
      .get<ApiResponse<ResponseModel[]>>(
        `${this.baseUrl}/doubts/responses/doubt/${doubtId}`
      )
      .pipe(map(res => res.data));
  }

  // ✅ FIXED: was /api/responses → /api/doubts/responses
  createResponse(doubtId: number, teacherId: number, responseText: string) {
    return this.http.post<ApiResponse<ResponseModel>>(
      `${this.baseUrl}/doubts/responses`,
      {
        doubtId,
        teacherId,
        responseText
      }
    );
  }
}