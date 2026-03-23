// src/app/features/doubt-clarification/student/services/doubt-api.ts
//author : Pavan Kuamr Jonnada
// This service manages all API interactions for the student's doubt clarification features, including creating doubts, fetching doubts and responses, and handling attachments. It abstracts the HTTP calls and provides a clean interface for the student components to interact with the backend API.
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../../environments/environment';
import {
  Doubt,
  DoubtResponse,
  DoubtAttachment,
  SubjectWithUnread,
  SubjectDropdownEntry,
} from '../models/doubt';

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

@Injectable({ providedIn: 'root' })
export class DoubtApiService {
  private http = inject(HttpClient);
  // Token is attached automatically by the AuthInterceptor — no IDs in URLs
  private base = `${environment.apiUrl}/api`;

  // ── Student: Doubts ──────────────────────────────────────────────────────

  /**
   * POST /api/doubts
   * studentId is resolved from JWT token by the backend — do NOT send it.
   * The backend also checks if the student has purchased the subject.
   */
  createDoubt(payload: {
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

  /**
   * GET /api/doubts/my
   * Returns all doubts for the logged-in student.
   */
  getMyDoubts(): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(`${this.base}/doubts/my`)
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * GET /api/doubts/my/subject/{subjectId}
   * Filters by exact subject row ID.
   */
  getMyDoubtsBySubjectId(subjectId: number): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(`${this.base}/doubts/my/subject/${subjectId}`)
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * GET /api/doubts/my/subject-name/{name}
   * Groups all doubts across every subjectId sharing that name
   * (e.g. JEE Mains Chemistry + JEE Advanced Chemistry together).
   */
  getMyDoubtsBySubjectName(name: string): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.base}/doubts/my/subject-name/${encodeURIComponent(name)}`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * GET /api/doubts/my/accessible-subjects
   * One entry per purchased subjectId with unread badge counts.
   * Use for notification badges. For the dropdown use getSubjectDropdown().
   */
  getAccessibleSubjects(): Observable<SubjectWithUnread[]> {
    return this.http
      .get<ApiResponse<SubjectWithUnread[]>>(
        `${this.base}/doubts/my/accessible-subjects`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * GET /api/doubts/my/subject-dropdown
   * Deduplicated — one entry per unique subject name.
   * Populate the dropdown with this; call getMyDoubtsBySubjectName() on selection.
   */
  getSubjectDropdown(): Observable<SubjectDropdownEntry[]> {
    return this.http
      .get<ApiResponse<SubjectDropdownEntry[]>>(
        `${this.base}/doubts/my/subject-dropdown`
      )
      .pipe(map((r) => r.data ?? []));
  }

  /**
   * GET /api/doubts/{id}
   * Returns the full doubt thread with all responses and attachments.
   * Also auto-marks all unread teacher responses as read (badge decrements).
   */
  getDoubtById(doubtId: number): Observable<Doubt> {
    return this.http
      .get<ApiResponse<Doubt>>(`${this.base}/doubts/${doubtId}`)
      .pipe(map((r) => r.data));
  }

  /**
   * PUT /api/doubts/{id}/resolve
   * Marks the doubt as RESOLVED. No request body needed.
   */
  resolveDoubt(doubtId: number): Observable<Doubt> {
    return this.http
      .put<ApiResponse<Doubt>>(`${this.base}/doubts/${doubtId}/resolve`, {})
      .pipe(map((r) => r.data));
  }

  // ── Responses ────────────────────────────────────────────────────────────

  /**
   * GET /api/doubts/responses/doubt/{doubtId}
   * Does NOT mark responses as read. Use getDoubtById() for the thread view.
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

  /**
   * PUT /api/doubts/responses/{responseId}/helpful?isHelpful=true|false
   */
  markHelpful(responseId: number, isHelpful: boolean): Observable<DoubtResponse> {
    return this.http
      .put<ApiResponse<DoubtResponse>>(
        `${this.base}/doubts/responses/${responseId}/helpful?isHelpful=${isHelpful}`,
        {}
      )
      .pipe(map((r) => r.data));
  }

  // ── Attachments ──────────────────────────────────────────────────────────

  /**
   * POST /api/doubts/{id}/attachments
   * Uploads a file to the student's own doubt.
   * Backend verifies ownership via token — 403 if not owner.
   */
  addAttachmentToDoubt(doubtId: number, file: File): Observable<DoubtAttachment> {
    const form = new FormData();
    form.append('file', file);
    return this.http
      .post<ApiResponse<DoubtAttachment>>(
        `${this.base}/doubts/${doubtId}/attachments`,
        form
      )
      .pipe(map((r) => r.data));
  }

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
  fileUrl(fileUrl: string): string {
    return `${environment.apiUrl}${fileUrl}`;
  }
}