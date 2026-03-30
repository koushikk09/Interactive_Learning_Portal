import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AdminFeedbackResponse,
  FeedbackFilters,
  UpdateStatusRequest,
} from '../models/feedback';

@Injectable({ providedIn: 'root' })
export class FeedbackService {
  private readonly base = 'http://localhost:8080/api/admin/feedback';

  constructor(private http: HttpClient) {}

  getAll(filters: FeedbackFilters = {}): Observable<AdminFeedbackResponse[]> {
    let params = new HttpParams();
    if (filters.type) params = params.set('type', filters.type);
    if (filters.source) params = params.set('source', filters.source);
    if (filters.status) params = params.set('status', filters.status);
    if (filters.severity) params = params.set('severity', filters.severity);
    return this.http.get<AdminFeedbackResponse[]>(this.base, { params });
  }

  getById(id: number): Observable<AdminFeedbackResponse> {
    return this.http.get<AdminFeedbackResponse>(`${this.base}/${id}`);
  }

  updateStatus(id: number, body: UpdateStatusRequest): Observable<AdminFeedbackResponse> {
    return this.http.patch<AdminFeedbackResponse>(`${this.base}/${id}/status`, body);
  }

  getByTest(testId: number): Observable<AdminFeedbackResponse[]> {
    return this.http.get<AdminFeedbackResponse[]>(`${this.base}/test/${testId}`);
  }

  getByCourse(courseId: number): Observable<AdminFeedbackResponse[]> {
    return this.http.get<AdminFeedbackResponse[]>(`${this.base}/course/${courseId}`);
  }
}