// src/app/features/doubt-clarification/teacher/services/teacher-doubt-api.ts
//author : Pavan Kuamr Jonnada  
// This service handles all API interactions related to teacher doubts, including fetching subjects, doubts, responses, and managing attachments.
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../../environments/environment';
import {
  Doubt,
  DoubtResponse,
  DoubtAttachment,
  DoubtStatus,
} from '../models/teacher-doubt';

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

@Injectable({ providedIn: 'root' })
export class TeacherDoubtApiService {
  private http = inject(HttpClient);
  // Token is attached automatically by the AuthInterceptor
  private base = `${environment.apiUrl}/api`;

  // ── Subjects ─────────────────────────────────────────────────────────────

  /**
   * GET /api/doubts/teacher/subjects
   * Returns sorted list of all distinct subject names in the system.
   */
  getTeacherSubjects(): Observable<string[]> {
    return this.http
      .get<ApiResponse<string[]>>(`${this.base}/doubts/teacher/subjects`)
      .pipe(map((r) => r.data ?? []));
  }

  // ── Doubts ────────────────────────────────────────────────────────────────

  /**
   * GET /api/doubts/subject-name/{name}?status=OPEN|RESPONDED|RESOLVED
   * Omit status (or pass 'ALL') to get all doubts for the subject.
   * Groups multiple course variants (JEE Mains + JEE Advanced) automatically.
   */
  getDoubtsBySubjectName(
    name: string,
    status?: DoubtStatus | 'ALL'
  ): Observable<Doubt[]> {
    const q = status && status !== 'ALL' ? `?status=${status}` : '';
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.base}/doubts/subject-name/${encodeURIComponent(name)}${q}`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * GET /api/doubts/subject/{subjectId}?status=OPEN|RESPONDED|RESOLVED
   * Use when the teacher wants doubts for a single course variant only.
   */
  getDoubtsBySubjectId(
    subjectId: number,
    status?: DoubtStatus | 'ALL'
  ): Observable<Doubt[]> {
    const q = status && status !== 'ALL' ? `?status=${status}` : '';
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.base}/doubts/subject/${subjectId}${q}`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * GET /api/doubts/{id}
   * Full thread with all responses and attachments.
   */
  getDoubtById(doubtId: number): Observable<Doubt> {
    return this.http
      .get<ApiResponse<Doubt>>(`${this.base}/doubts/${doubtId}`)
      .pipe(map((r) => r.data));
  }

  // ── Responses ─────────────────────────────────────────────────────────────

  /**
   * GET /api/doubts/responses/doubt/{doubtId}
   */
  getResponsesByDoubt(doubtId: number): Observable<DoubtResponse[]> {
    return this.http
      .get<ApiResponse<DoubtResponse[]>>(
        `${this.base}/doubts/responses/doubt/${doubtId}`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * POST /api/doubts/responses
   * responderId and responderRole are resolved from the JWT — do NOT send them.
   * When a teacher responds, the doubt status automatically changes to RESPONDED.
   */
  createResponse(payload: {
    doubtId: number;
    responseText: string;
    relatedVideoId?: number | null;
    relatedTopicId?: number | null;
  }): Observable<DoubtResponse> {
    return this.http
      .post<ApiResponse<DoubtResponse>>(
        `${this.base}/doubts/responses`,
        payload
      )
      .pipe(map((r) => r.data));
  }

  // ── Attachments ────────────────────────────────────────────────────────────

  /**
   * POST /api/doubts/responses/{responseId}/attachments
   */
  addAttachmentToResponse(
    responseId: number,
    file: File
  ): Observable<DoubtAttachment> {
    const form = new FormData();
    form.append('file', file);
    return this.http
      .post<ApiResponse<DoubtAttachment>>(
        `${this.base}/doubts/responses/${responseId}/attachments`,
        form
      )
      .pipe(map((r) => r.data));
  }

  /** Builds a fully-qualified URL from a fileUrl (/api/files/<uuid>.ext) */
  fileUrl(url: string): string {
    return `${environment.apiUrl}${url}`;
  }
}