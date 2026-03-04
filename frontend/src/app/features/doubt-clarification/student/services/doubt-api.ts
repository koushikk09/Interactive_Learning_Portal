import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Doubt } from '../models/doubt';
import { Observable, map } from 'rxjs';

// ✅ FIXED: ApiResponse defined locally — doubt backend DOES use ApiResponse wrapper
// subject backend does NOT, so ApiResponse was removed from subject.model.ts
interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  error: any;
}

@Injectable({ providedIn: 'root' })
export class DoubtService {

  private baseUrl = 'http://localhost:8080/api/doubts';

  constructor(private http: HttpClient) {}

  getStudentSubjectDoubts(
    studentId: number,
    subjectId: number
  ): Observable<Doubt[]> {
    return this.http
      .get<ApiResponse<Doubt[]>>(
        `${this.baseUrl}/student/${studentId}/subject/${subjectId}`
      )
      .pipe(map(res => res.data));
  }

  getDoubtById(doubtId: number): Observable<Doubt> {
    return this.http
      .get<ApiResponse<Doubt>>(`${this.baseUrl}/${doubtId}`)
      .pipe(map(res => res.data));
  }

  createDoubt(payload: {
    studentId: number;
    subjectId: number;
    title: string;
    questionText: string;
  }): Observable<Doubt> {
    return this.http
      .post<ApiResponse<Doubt>>(this.baseUrl, payload)
      .pipe(map(res => res.data));
  }

  uploadAttachment(file: File, doubtId: number) {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('doubtId', String(doubtId));
    return this.http.post('http://localhost:8080/api/files/upload', formData);
  }

  markResolved(doubtId: number) {
    return this.http.put(`${this.baseUrl}/${doubtId}/resolve`, {});
  }
}