// doubt-api.ts (student DoubtService)
// FIXES:
//   1. uploadAttachment URL: was /api/files/upload → must be /api/doubts/files/upload
//   All other doubt endpoints were already correct.

import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Doubt } from '../models/doubt';

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  error: any;
}

export interface StudentSummary {
  studentId: number;
  studentName: string;
  studentEmail: string;
  profileImageUrl: string | null;
  lastDoubtTimestamp: string;
  totalDoubts: number;
  openDoubts: number;
  unreadCount: number;
}

@Injectable({ providedIn: 'root' })
export class DoubtService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api';

  // ── Student Methods ──────────────────────────────────────

  /** Student: get own doubts for a subject */
  getStudentSubjectDoubts(studentId: number, subjectId: number): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.baseUrl}/doubts/student/${studentId}/subject/${subjectId}`
      )
      .pipe(map(res => res.data ?? []));
  }

  /** Get all doubts for a student */
  getAllStudentDoubts(studentId: number): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(`${this.baseUrl}/doubts/student/${studentId}`)
      .pipe(map(res => res.data ?? []));
  }

  /** Get full doubt details by ID */
  getDoubtById(doubtId: number): Observable<Doubt> {
    return this.http
      .get<ApiResponse<Doubt>>(`${this.baseUrl}/doubts/${doubtId}`)
      .pipe(map(res => res.data));
  }

  /** Create a new doubt */
  createDoubt(payload: {
    studentId: number;
    subjectId: number;
    title: string;
    questionText: string;
    courseId?: number;
  }): Observable<Doubt> {
    return this.http
      .post<ApiResponse<Doubt>>(`${this.baseUrl}/doubts`, payload)
      .pipe(map(res => res.data));
  }

  /**
   * Upload file attachment
   * FIX: was /api/files/upload → correct path is /api/doubts/files/upload
   */
  uploadAttachment(file: File, doubtId: number): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('doubtId', doubtId.toString());
    // ✅ FIXED URL
    return this.http.post(`${this.baseUrl}/doubts/files/upload`, formData);
  }

  /** Mark doubt resolved — API uses PUT */
  markResolved(doubtId: number): Observable<any> {
    return this.http
      .put<ApiResponse<Doubt>>(`${this.baseUrl}/doubts/${doubtId}/resolve`, {})
      .pipe(map(res => res.data));
  }

  /** Get unread response count for student */
  getUnreadCount(studentId: number, subjectId?: number): Observable<number> {
    const url = subjectId
      ? `${this.baseUrl}/doubts/student/${studentId}/unread-count?subjectId=${subjectId}`
      : `${this.baseUrl}/doubts/student/${studentId}/unread-count`;
    return this.http
      .get<ApiResponse<number>>(url)
      .pipe(map(res => res.data));
  }
}