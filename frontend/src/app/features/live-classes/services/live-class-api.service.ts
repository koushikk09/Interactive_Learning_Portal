// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './liveclass.tokens';
import {
  AttendanceReportResponse,
  CreateLiveClassRequest,
  LiveClass,
  LiveClassCountsResponse,
  LiveClassDetailsResponse,
  LiveClassRecordingResponse,
  LiveClassStatus,
  LiveClassSummaryResponse
} from '../models/live-class.models';

@Injectable({ providedIn: 'root' })
export class LiveClassApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);
  private readonly endpoint = `${this.baseUrl}/api/live-classes`;

  createInstant(request: CreateLiveClassRequest): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.endpoint}/instant`, request);
  }

  schedule(request: CreateLiveClassRequest): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.endpoint}/schedule`, request);
  }

  start(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.endpoint}/${id}/start`, {});
  }

  end(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.endpoint}/${id}/end`, {});
  }

  update(id: number, request: Partial<CreateLiveClassRequest>): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.endpoint}/${id}`, request);
  }

  delete(id: number): Observable<string> {
    return this.http.delete(`${this.endpoint}/${id}`, { responseType: 'text' });
  }

  getAll(): Observable<LiveClass[]> {
    return this.http.get<LiveClass[]>(this.endpoint);
  }

  getById(id: number): Observable<LiveClass> {
    return this.http.get<LiveClass>(`${this.endpoint}/${id}`);
  }

  getUpcoming(): Observable<LiveClass[]> {
    return this.http.get<LiveClass[]>(`${this.endpoint}/upcoming`);
  }

  getOngoing(): Observable<LiveClass[]> {
    return this.http.get<LiveClass[]>(`${this.endpoint}/ongoing`);
  }

  getCompleted(): Observable<LiveClass[]> {
    return this.http.get<LiveClass[]>(`${this.endpoint}/completed`);
  }

  getCounts(id: number): Observable<LiveClassCountsResponse> {
    return this.http.get<LiveClassCountsResponse>(`${this.endpoint}/${id}/counts`);
  }

  getSessionSummary(id: number): Observable<LiveClassSummaryResponse> {
    return this.http.get<LiveClassSummaryResponse>(`${this.endpoint}/${id}/summary`);
  }

  getSessionDetails(id: number): Observable<LiveClassDetailsResponse> {
    return this.http.get<LiveClassDetailsResponse>(`${this.endpoint}/${id}/details`);
  }

  getSessionSummaries(status?: LiveClassStatus): Observable<LiveClassSummaryResponse[]> {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.http.get<LiveClassSummaryResponse[]>(`${this.endpoint}/summaries`, { params });
  }

  getAttendanceReport(id: number): Observable<AttendanceReportResponse> {
    return this.http.get<AttendanceReportResponse>(`${this.endpoint}/${id}/attendance-report`);
  }

  getCourseAttendanceReport(courseId: number): Observable<AttendanceReportResponse> {
    return this.http.get<AttendanceReportResponse>(`${this.endpoint}/course/${courseId}/attendance-report`);
  }

  uploadRecording(classId: number, file: File, durationSeconds?: number): Observable<LiveClassRecordingResponse> {
    const formData = new FormData();
    formData.append('file', file);

    let params = new HttpParams();
    if (typeof durationSeconds === 'number') {
      params = params.set('durationSeconds', durationSeconds);
    }

    return this.http.post<LiveClassRecordingResponse>(`${this.endpoint}/${classId}/recordings`, formData, {
      params
    });
  }

  getRecordings(classId: number): Observable<LiveClassRecordingResponse[]> {
    return this.http.get<LiveClassRecordingResponse[]>(`${this.endpoint}/${classId}/recordings`);
  }
}

