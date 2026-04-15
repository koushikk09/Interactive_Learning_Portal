import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  InstructorLookupOption,
  InstructorQuestionMutationRequest,
  InstructorQuestionSearchFilters,
  InstructorQuestionView,
  InstructorSubjectTestCreateRequest,
  InstructorSubjectTestUpdateRequest,
  InstructorSubjectTestView,
} from '../models/instructor-subject-test.models';

@Injectable({
  providedIn: 'root',
})
export class InstructorSubjectTestsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/instructor/subject-tests';

  listTests(subjectId?: number | null): Observable<InstructorSubjectTestView[]> {
    let params = new HttpParams();
    if (subjectId != null) {
      params = params.set('subjectId', subjectId);
    }
    return this.http.get<InstructorSubjectTestView[]>(this.baseUrl, { params });
  }

  getTest(testId: number): Observable<InstructorSubjectTestView> {
    return this.http.get<InstructorSubjectTestView>(`${this.baseUrl}/${testId}`);
  }

  createTest(payload: InstructorSubjectTestCreateRequest): Observable<InstructorSubjectTestView> {
    return this.http.post<InstructorSubjectTestView>(this.baseUrl, payload);
  }

  updateTest(testId: number, payload: InstructorSubjectTestUpdateRequest): Observable<InstructorSubjectTestView> {
    return this.http.put<InstructorSubjectTestView>(`${this.baseUrl}/${testId}`, payload);
  }

  replaceQuestions(testId: number, payload: InstructorQuestionMutationRequest): Observable<InstructorSubjectTestView> {
    return this.http.put<InstructorSubjectTestView>(`${this.baseUrl}/${testId}/questions`, payload);
  }

  deleteTest(testId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${testId}`);
  }

  listExams(): Observable<InstructorLookupOption[]> {
    return this.http.get<InstructorLookupOption[]>(`${this.baseUrl}/catalog/exams`);
  }

  listSubjects(examId: number): Observable<InstructorLookupOption[]> {
    return this.http.get<InstructorLookupOption[]>(`${this.baseUrl}/catalog/subjects`, {
      params: { examId },
    });
  }

  listQuestions(filters: InstructorQuestionSearchFilters): Observable<InstructorQuestionView[]> {
    let params = new HttpParams()
      .set('examId', filters.examId)
      .set('subjectId', filters.subjectId);

    if (filters.topicId != null) {
      params = params.set('topicId', filters.topicId);
    }

    if (filters.chapterId != null) {
      params = params.set('chapterId', filters.chapterId);
    }

    if (filters.questionType && filters.questionType !== 'ALL') {
      params = params.set('questionType', filters.questionType);
    }

    if (filters.search?.trim()) {
      params = params.set('search', filters.search.trim());
    }

    return this.http.get<InstructorQuestionView[]>(`${this.baseUrl}/catalog/questions`, { params });
  }

  listTopics(subjectId: number): Observable<InstructorLookupOption[]> {
    return this.http.get<InstructorLookupOption[]>(`${this.baseUrl}/catalog/topics`, {
      params: { subjectId },
    });
  }

  listChapters(subjectId: number, topicId: number): Observable<InstructorLookupOption[]> {
    return this.http.get<InstructorLookupOption[]>(`${this.baseUrl}/catalog/chapters`, {
      params: { subjectId, topicId },
    });
  }
}
