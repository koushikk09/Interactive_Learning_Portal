// response-service.ts (student side)
// FIXES:
//   1. createResponse URL: was /api/responses → must be /api/doubts/responses
//   2. getResponsesByDoubt URL: was /api/responses/doubt/:id → must be /api/doubts/responses/doubt/:id
//   3. markHelpful URL: was /api/responses/:id/helpful → must be /api/doubts/responses/:id/helpful

import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  error: any;
}

export interface DoubtResponse {
  id: number;
  doubtId: number;
  teacherId: number;
  teacherName: string;
  teacherProfileImage: string | null;
  responseText: string;
  relatedVideoId: number | null;
  relatedTopicId: number | null;
  isHelpful: boolean | null;
  isRead: boolean;
  createdAt: string;
  updatedAt: string;
}

@Injectable({ providedIn: 'root' })
export class ResponseService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api';

  // ✅ FIXED: /api/responses → /api/doubts/responses
  createResponse(payload: {
    doubtId: number;
    teacherId: number;
    responseText: string;
    relatedVideoId?: number | null;
    relatedTopicId?: number | null;
  }): Observable<DoubtResponse> {
    return this.http
      .post<ApiResponse<DoubtResponse>>(`${this.baseUrl}/doubts/responses`, payload)
      .pipe(map(res => res.data));
  }

  // ✅ FIXED: /api/responses/doubt/:id → /api/doubts/responses/doubt/:id
  getResponsesByDoubt(doubtId: number): Observable<DoubtResponse[]> {
    return this.http
      .get<ApiResponse<DoubtResponse[]>>(`${this.baseUrl}/doubts/responses/doubt/${doubtId}`)
      .pipe(map(res => res.data ?? []));
  }

  // ✅ FIXED: /api/responses/:id/helpful → /api/doubts/responses/:id/helpful
  markHelpful(responseId: number, isHelpful: boolean): Observable<DoubtResponse> {
    return this.http
      .put<ApiResponse<DoubtResponse>>(
        `${this.baseUrl}/doubts/responses/${responseId}/helpful?isHelpful=${isHelpful}`,
        {}
      )
      .pipe(map(res => res.data));
  }
}