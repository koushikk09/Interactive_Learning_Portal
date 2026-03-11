import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../shared/models/api-response';
import {
  Doubt,
  DoubtResponse,
  DoubtAttachment,
  DoubtResponseAttachment,
  SubjectWithUnread,
} from '../models/doubt';

@Injectable({ providedIn: 'root' })
export class DoubtApiService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8080/api';

  // ── Doubts ──────────────────────────────────────────────────────────────

  /** POST /api/doubts */
  createDoubt(payload: {
    studentId: number;
    subjectId: number;
    chapterId?: number;
    topicId?: number;
    title: string;
    questionText: string;
  }): Observable<Doubt> {
    return this.http
      .post<ApiResponse<Doubt>>(`${this.base}/doubts`, payload)
      .pipe(map((r) => r.data));
  }

  /** GET /api/doubts/{id} — also marks responses read server-side */
  getDoubtById(doubtId: number): Observable<Doubt> {
    return this.http
      .get<ApiResponse<Doubt>>(`${this.base}/doubts/${doubtId}`)
      .pipe(map((r) => r.data));
  }

  /** PUT /api/doubts/{id}/resolve */
  resolveDoubt(doubtId: number): Observable<Doubt> {
    return this.http
      .put<ApiResponse<Doubt>>(`${this.base}/doubts/${doubtId}/resolve`, {})
      .pipe(map((r) => r.data));
  }

  /** GET /api/doubts/student/{studentId} */
  getStudentDoubts(studentId: number): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(`${this.base}/doubts/student/${studentId}`)
      .pipe(map((r) => r.data ?? []));
  }

  /** GET /api/doubts/student/{studentId}/subject/{subjectId} */
  getStudentDoubtsBySubjectId(
    studentId: number,
    subjectId: number
  ): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.base}/doubts/student/${studentId}/subject/${subjectId}`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /** GET /api/doubts/student/{studentId}/subject-name/{name}
   *  Groups JEE + EAMCET subjects under one name automatically */
  getStudentDoubtsBySubjectName(
    studentId: number,
    name: string
  ): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.base}/doubts/student/${studentId}/subject-name/${encodeURIComponent(name)}`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /** GET /api/doubts/student/{studentId}/accessible-subjects
   *  Returns sidebar subjects with unread badge counts */
  getAccessibleSubjects(studentId: number): Observable<SubjectWithUnread[]> {
    return this.http
      .get<ApiResponse<SubjectWithUnread[]>>(
        `${this.base}/doubts/student/${studentId}/accessible-subjects`
      )
      .pipe(map((r) => r.data ?? []));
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

  /** PUT /api/doubts/responses/{responseId}/helpful?isHelpful=true */
  markHelpful(
    responseId: number,
    isHelpful: boolean
  ): Observable<DoubtResponse> {
    return this.http
      .put<ApiResponse<DoubtResponse>>(
        `${this.base}/doubts/responses/${responseId}/helpful?isHelpful=${isHelpful}`,
        {}
      )
      .pipe(map((r) => r.data));
  }

  // ── Attachments ──────────────────────────────────────────────────────────

  /** POST /api/doubts/{id}/attachments */
  addAttachmentToDoubt(
    doubtId: number,
    file: File
  ): Observable<DoubtAttachment> {
    const form = new FormData();
    form.append('file', file);
    return this.http
      .post<ApiResponse<DoubtAttachment>>(
        `${this.base}/doubts/${doubtId}/attachments`,
        form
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