import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Attendance,
  LiveClass,
  LiveClassRecording,
  Poll,
  PollCreateRequest,
  PollVoteRequest,
  ZegoConfigResponse,
  ZegoTokenRequest,
  ZegoTokenResponse,
  UserProfileResponse,
} from '../models/live-session.model';
import { environment } from '../../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api`;

  // ── Live Classes ───────────────────────────────────────────────────────────

  getAllClasses(): Observable<LiveClass[]> {
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes`);
  }

  getTeacherClasses(teacherId?: number): Observable<LiveClass[]> {
    const query = teacherId && teacherId > 0 ? `?teacherId=${teacherId}` : '';
    return this.http.get<LiveClass[]>(`${this.baseUrl}/teacher/live-classes${query}`);
  }

  getTeacherCourses(teacherId: number): Observable<Array<{ id: number; title: string }>> {
    return this.http.get<Array<{ id: number; title: string }>>(
      `${environment.apiUrl}/api/courses/teacher/${teacherId}`
    );
  }

  getClassById(id: number): Observable<LiveClass> {
    return this.http.get<LiveClass>(`${this.baseUrl}/live-classes/${id}`);
  }

  createInstantClass(payload: Partial<LiveClass>): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.baseUrl}/teacher/live-classes/instant`, payload);
  }

  scheduleClass(payload: Partial<LiveClass>): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.baseUrl}/teacher/live-classes/schedule`, payload);
  }

  updateClass(id: number, payload: Partial<LiveClass>): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}`, payload);
  }

  startClass(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}/start`, {});
  }

  endClass(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}/end`, {});
  }

  deleteClass(id: number): Observable<string> {
    return this.http.delete(`${this.baseUrl}/teacher/live-classes/${id}`, { responseType: 'text' });
  }

  // ── Attendance ─────────────────────────────────────────────────────────────

  teacherJoinClass(liveClassId: number): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.baseUrl}/teacher/live-classes/${liveClassId}/join`, {});
  }

  teacherLeaveClass(liveClassId: number): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.baseUrl}/teacher/live-classes/${liveClassId}/leave`, {});
  }

  studentJoinClass(liveClassId: number, studentId: number): Observable<Attendance> {
    return this.http.post<Attendance>(`${this.baseUrl}/student/live-classes/${liveClassId}/join`, { studentId });
  }

  studentLeaveClass(liveClassId: number, studentId: number): Observable<Attendance> {
    return this.http.post<Attendance>(`${this.baseUrl}/student/live-classes/${liveClassId}/leave`, { studentId });
  }

  // ── Polls ──────────────────────────────────────────────────────────────────

  createPoll(payload: PollCreateRequest): Observable<Poll> {
    return this.http.post<Poll>(`${this.baseUrl}/teacher/polls`, payload);
  }

  votePoll(pollId: number, payload: PollVoteRequest): Observable<Poll> {
    return this.http.post<Poll>(`${this.baseUrl}/student/polls/${pollId}/vote`, payload);
  }

  closePoll(pollId: number): Observable<Poll> {
    return this.http.put<Poll>(`${this.baseUrl}/teacher/polls/${pollId}/close`, {});
  }

  getPollsByClass(liveClassId: number): Observable<Poll[]> {
    return this.http.get<Poll[]>(`${this.baseUrl}/polls/live-class/${liveClassId}`);
  }

  // ── Recordings ─────────────────────────────────────────────────────────────

  uploadRecording(liveClassId: number, file: Blob, durationSeconds?: number): Observable<LiveClassRecording> {
    const form = new FormData();
    form.append('file', file, `live-class-${liveClassId}-${Date.now()}.webm`);
    const query = durationSeconds && durationSeconds > 0 ? `?durationSeconds=${durationSeconds}` : '';
    return this.http.post<LiveClassRecording>(
      `${this.baseUrl}/teacher/live-classes/${liveClassId}/recordings${query}`,
      form
    );
  }

  listRecordings(liveClassId: number): Observable<LiveClassRecording[]> {
    return this.http.get<LiveClassRecording[]>(
      `${this.baseUrl}/teacher/live-classes/${liveClassId}/recordings`
    );
  }

  /**
   * Build a streamable URL for a recording (does not make an HTTP call).
   * The browser uses this directly in a <video src="..."> element.
   */
  getRecordingStreamUrl(recordingId: number): string {
    return `${this.baseUrl}/teacher/live-classes/recordings/${recordingId}/stream`;
  }

  getRecordingBlob(recordingId: number): Observable<Blob> {
    return this.http.get(
      `${this.baseUrl}/teacher/live-classes/recordings/${recordingId}/stream`,
      { responseType: 'blob' }
    );
  }

  // ── Zego ───────────────────────────────────────────────────────────────────

  getZegoToken(payload: ZegoTokenRequest): Observable<ZegoTokenResponse> {
    return this.http.post<ZegoTokenResponse>(`${this.baseUrl}/zego/token`, payload);
  }

  getZegoConfig(): Observable<ZegoConfigResponse> {
    return this.http.get<ZegoConfigResponse>(`${this.baseUrl}/zego/config`);
  }

  // ── Profile ────────────────────────────────────────────────────────────────

  /**
   * Requires Authorization header — only call when the user is logged in.
   * Used by live-room to recover userId/displayName when session storage is incomplete.
   */
  getCurrentProfile(): Observable<UserProfileResponse> {
    return this.http.get<UserProfileResponse>(`${this.baseUrl}/auth/me`);
  }
}
