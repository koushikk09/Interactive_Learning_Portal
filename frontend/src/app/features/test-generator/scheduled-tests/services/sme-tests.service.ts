import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import {
  coercePageResult,
  SmeExamPattern,
  SmeExamPatternUpsertRequest,
  SmeAddQuestionsRequest,
  SmeAuditLogView,
  SmeQuestionPreviewView,
  SmeReorderQuestionsRequest,
  SmeRemoveQuestionsRequest,
  SmeScheduleRequest,
  SmeSuggestionResponse,
  SmeSuggestRequest,
  SmeTestCreateRequest,
  SmeTestsListFilters,
  SmeTestSubjectProgress,
  SmeTestUpdateRequest,
  SmeTestView,
  SmeValidationResponse,
  SpringPageResponse,
  UiPageResult,
} from '../models/sme-test.models';

@Injectable({
  providedIn: 'root',
})
export class SmeTestsService {
  private readonly http = inject(HttpClient);
  private get baseUrl() {
    return this.isTeacherRole()
      ? 'http://localhost:8080/api/teacher/sme/tests'
      : 'http://localhost:8080/api/admin/test-management/tests';
  }
  private get examPatternUrlBase() {
    return this.isTeacherRole()
      ? 'http://localhost:8080/api/teacher/sme/exams'
      : 'http://localhost:8080/api/admin/test-management/patterns';
  }

  listTests(filters: SmeTestsListFilters = {}): Observable<UiPageResult<SmeTestView>> {
    let params = new HttpParams()
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 10);

    if (filters.status && filters.status !== 'ALL') {
      params = params.set('status', filters.status);
    }

    if (filters.examCode) {
      params = params.set('examCode', filters.examCode);
    }

    return this.http
      .get<SpringPageResponse<SmeTestView>>(`${this.baseUrl}`, { params })
      .pipe(map(response => coercePageResult(response)));
  }

  getTest(testId: number): Observable<SmeTestView> {
    return this.http.get<SmeTestView>(`${this.baseUrl}/${testId}`);
  }

  createTest(payload: SmeTestCreateRequest): Observable<SmeTestView> {
    return this.http.post<SmeTestView>(this.baseUrl, payload);
  }

  saveExamPattern(examCode: string, payload: SmeExamPatternUpsertRequest): Observable<SmeExamPattern> {
    return this.http.post<SmeExamPattern>(`${this.examPatternUrlBase}/${examCode}/pattern`, payload);
  }

  updateTest(testId: number, payload: SmeTestUpdateRequest): Observable<SmeTestView> {
    return this.http.put<SmeTestView>(`${this.baseUrl}/${testId}`, payload);
  }

  cloneTest(testId: number): Observable<SmeTestView> {
    return this.http.post<SmeTestView>(`${this.baseUrl}/${testId}/clone`, {});
  }

  addQuestions(testId: number, payload: SmeAddQuestionsRequest): Observable<SmeTestView> {
    return this.http.post<SmeTestView>(`${this.baseUrl}/${testId}/questions`, payload);
  }

  replaceQuestions(testId: number, payload: SmeAddQuestionsRequest): Observable<SmeTestView> {
    return this.http.put<SmeTestView>(`${this.baseUrl}/${testId}/questions`, payload);
  }

  removeQuestions(testId: number, payload: SmeRemoveQuestionsRequest): Observable<SmeTestView> {
    return this.http.request<SmeTestView>('DELETE', `${this.baseUrl}/${testId}/questions`, { body: payload });
  }

  reorderQuestions(testId: number, payload: SmeReorderQuestionsRequest): Observable<SmeTestView> {
    return this.http.post<SmeTestView>(`${this.baseUrl}/${testId}/questions/reorder`, payload);
  }

  resetQuestions(testId: number, version: number): Observable<SmeTestView> {
    const params = new HttpParams().set('version', version);
    return this.http.post<SmeTestView>(`${this.baseUrl}/${testId}/questions/reset`, {}, { params });
  }

  getProgress(testId: number): Observable<{ subjects: SmeTestSubjectProgress[] }> {
    return this.http.get<{ subjects: SmeTestSubjectProgress[] }>(`${this.baseUrl}/${testId}/progress`);
  }

  validateTest(testId: number): Observable<SmeValidationResponse> {
    return this.http.post<SmeValidationResponse>(`${this.baseUrl}/${testId}/validate`, {});
  }

  validateSection(testId: number, subjectId: number, sectionName?: string | null): Observable<SmeValidationResponse> {
    let params = new HttpParams().set('subjectId', subjectId);
    if (sectionName) {
      params = params.set('sectionName', sectionName);
    }

    return this.http.post<SmeValidationResponse>(`${this.baseUrl}/${testId}/validate/section`, {}, { params });
  }

  suggestQuestions(testId: number, payload: SmeSuggestRequest = {}): Observable<SmeSuggestionResponse> {
    return this.http.post<SmeSuggestionResponse>(`${this.baseUrl}/${testId}/suggestions`, payload);
  }

  publishTest(testId: number, payload: SmeScheduleRequest): Observable<SmeTestView> {
    return this.http.post<SmeTestView>(`${this.baseUrl}/${testId}/schedule`, payload);
  }

  updatePublishSchedule(testId: number, payload: SmeScheduleRequest): Observable<SmeTestView> {
    return this.http.put<SmeTestView>(`${this.baseUrl}/${testId}/schedule`, payload);
  }

  unpublish(testId: number, version: number): Observable<SmeTestView> {
    const params = new HttpParams().set('version', version);
    return this.http.post<SmeTestView>(`${this.baseUrl}/${testId}/unpublish`, {}, { params });
  }

  deleteTest(testId: number, version: number): Observable<void> {
    const params = new HttpParams().set('version', version);
    return this.http.delete<void>(`${this.baseUrl}/${testId}`, { params });
  }

  previewTest(testId: number): Observable<SmeQuestionPreviewView[]> {
    return this.http.get<SmeQuestionPreviewView[]>(`${this.baseUrl}/${testId}/preview`);
  }

  getAuditLogs(testId: number, page = 0, size = 20): Observable<SmeAuditLogView[]> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<SmeAuditLogView[]>(`${this.baseUrl}/${testId}/logs`, { params });
  }

  private isTeacherRole(): boolean {
    return (sessionStorage.getItem('role') || '').toUpperCase() === 'TEACHER';
  }
}

