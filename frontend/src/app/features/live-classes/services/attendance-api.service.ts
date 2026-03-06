// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './liveclass.tokens';
import {
  Attendance,
  AttendanceReportResponse,
  AttendanceRequest,
  AttendanceStatus
} from '../models/live-class.models';

@Injectable({ providedIn: 'root' })
export class AttendanceApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);
  private readonly endpoint = `${this.baseUrl}/api/v1/attendance`;

  markAttendance(request: AttendanceRequest): Observable<Attendance> {
    return this.http.post<Attendance>(`${this.endpoint}/mark`, request);
  }

  updateAttendance(liveClassId: number, studentId: number, status: AttendanceStatus): Observable<Attendance> {
    const params = new HttpParams()
      .set('liveClassId', liveClassId)
      .set('studentId', studentId)
      .set('status', status);

    return this.http.put<Attendance>(`${this.endpoint}/update`, {}, { params });
  }

  getStudentAttendance(liveClassId: number, studentId: number): Observable<Attendance> {
    const params = new HttpParams()
      .set('liveClassId', liveClassId)
      .set('studentId', studentId);

    return this.http.get<Attendance>(`${this.endpoint}/student`, { params });
  }

  getAttendanceReport(liveClassId: number): Observable<AttendanceReportResponse> {
    return this.http.get<AttendanceReportResponse>(`${this.endpoint}/report/${liveClassId}`);
  }
}

