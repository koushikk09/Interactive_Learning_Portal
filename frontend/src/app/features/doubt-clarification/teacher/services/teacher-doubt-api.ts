import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../shared/models/api-response';
import {
  Doubt,
  DoubtResponse,
  DoubtStatus,
  DoubtResponseAttachment,
} from '../models/teacher-doubt';

@Injectable({ providedIn: 'root' })
export class TeacherDoubtApiService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8080/api';

  // ── Subject helpers ──────────────────────────────────────────────────────

  /** GET /api/doubts/teacher/subjects — distinct subject name strings */
  getTeacherSubjects(): Observable<string[]> {
    return this.http
      .get<ApiResponse<string[]>>(`${this.base}/doubts/teacher/subjects`)
      .pipe(map((r) => r.data ?? []));
  }

  // ── Doubts ───────────────────────────────────────────────────────────────

  /** GET /api/doubts/subject-name/{name}?status=OPEN */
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

  /** GET /api/doubts/{id} */
  getDoubtById(doubtId: number): Observable<Doubt> {
    return this.http
      .get<ApiResponse<Doubt>>(`${this.base}/doubts/${doubtId}`)
      .pipe(map((r) => r.data));
  }

  // ── Responses ────────────────────────────────────────────────────────────

  /** GET /api/doubts/responses/doubt/{doubtId} */
  getResponsesByDoubt(doubtId: number): Observable<DoubtResponse[]> {
    return this.http
      .get<ApiResponse<DoubtResponse[]>>(
        `${this.base}/doubts/responses/doubt/${doubtId}`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /** POST /api/doubts/responses */
  createResponse(payload: {
    doubtId: number;
    responderId: number;
    responderRole: 'TEACHER' | 'STUDENT';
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

  /** POST /api/doubts/responses/{responseId}/attachments */
  addAttachmentToResponse(
    responseId: number,
    file: File
  ): Observable<DoubtResponseAttachment> {
    const form = new FormData();
    form.append('file', file);
    return this.http
      .post<ApiResponse<DoubtResponseAttachment>>(
        `${this.base}/doubts/responses/${responseId}/attachments`,
        form
      )
      .pipe(map((r) => r.data));
  }
}