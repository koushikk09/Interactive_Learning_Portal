import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { forkJoin, Observable, of } from 'rxjs';
import {
  SmeCreateQuestionRequest,
  LookupOption,
  SmeQuestionPreviewView,
  SmeQuestionSearchFilters,
  SmeQuestionSearchResponse,
  CreateQuestionResponse,
} from '../models/sme-test.models';

@Injectable({
  providedIn: 'root',
})
export class QuestionsService {
  private readonly http = inject(HttpClient);
  private readonly adminQuestionsUrl = 'http://localhost:8080/api/admin/test-management/questions';
  private get baseUrl() {
    return this.isTeacherRole()
      ? 'http://localhost:8080/api/teacher/sme/questions'
      : 'http://localhost:8080/api/admin/test-management/questions';
  }

  searchQuestions(filters: SmeQuestionSearchFilters): Observable<SmeQuestionSearchResponse> {
    let params = new HttpParams();

    const filterEntries = {
      examCode: filters.examCode ?? undefined,
      subjectId: filters.subjectId ?? undefined,
      topicId: filters.topicId ?? undefined,
      chapterId: filters.chapterId ?? undefined,
      difficulty: filters.difficulty ?? undefined,
      questionType: filters.questionType ?? undefined,
      page: filters.page ?? 0,
      size: filters.size ?? 12,
      patternOnly: filters.patternOnly ?? true,
    };

    Object.entries(filterEntries).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        params = params.set(key, value);
      }
    });

    const searchUrl = this.isTeacherRole() 
      ? `${this.baseUrl}/search`
      : 'http://localhost:8080/api/admin/test-management/questions/search';
    return this.http.get<SmeQuestionSearchResponse>(searchUrl, { params });
  }

  getQuestionPreview(questionId: number): Observable<SmeQuestionPreviewView> {
    return this.http.get<SmeQuestionPreviewView>(`${this.baseUrl}/${questionId}`);
  }

  getQuestionPreviews(questionIds: number[]): Observable<SmeQuestionPreviewView[]> {
    const uniqueIds = [...new Set(questionIds.filter(Boolean))];

    if (!uniqueIds.length) {
      return of([]);
    }

    return forkJoin(uniqueIds.map(questionId => this.getQuestionPreview(questionId)));
  }

  getTopicsBySubject(subjectId: number): Observable<LookupOption[]> {
    const url = this.isTeacherRole()
      ? `http://localhost:8080/api/topics/subject/${subjectId}`
      : `http://localhost:8080/api/admin/hierarchy/subjects/${subjectId}/topics`;
    return this.http.get<LookupOption[]>(url);
  }

  getChaptersByTopic(topicId: number): Observable<LookupOption[]> {
    const url = this.isTeacherRole()
      ? `http://localhost:8080/api/chapters/topic/${topicId}`
      : `http://localhost:8080/api/admin/hierarchy/topics/${topicId}/chapters`;
    return this.http.get<LookupOption[]>(url);
  }

  createAdminQuestion(payload: SmeCreateQuestionRequest): Observable<CreateQuestionResponse> {
    return this.http.post<CreateQuestionResponse>(this.adminQuestionsUrl, payload);
  }

  uploadAdminQuestionsPdf(formData: FormData): Observable<any> {
    return this.http.post(`${this.adminQuestionsUrl}/upload-pdf`, formData);
  }

  private isTeacherRole(): boolean {
    return (sessionStorage.getItem('role') || '').toUpperCase() === 'TEACHER';
  }
}

