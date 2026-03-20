import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type LiveClassStatus = 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';

export interface LiveClass {
  id: number;
  courseId: number;
  subjectId: number;
  teacherId: number;
  title: string;
  scheduledTime: string;
  durationMinutes: number;
  meetingLink: string;
  allowRecording: boolean;
  status: LiveClassStatus;
  isLive?: boolean;
  recordingUrl?: string | null;
  recordingDurationMinutes?: number | null;
  totalAttended?: number;
  quizScore?: number | null;
  quizScorePercentage?: number | null;
}

export interface LookupItem {
  id: number;
  name: string;
}

export interface LiveClassLookups {
  teachers: LookupItem[];
  courses: LookupItem[];
  subjects: LookupItem[];
}

export interface AttendanceRequest {
  liveClassId: number;
  studentId: number;
  status: 'PRESENT' | 'LEFT' | 'ABSENT';
}

export interface Poll {
  id: number;
  liveClassId: number;
  question: string;
  options: string[];
  votes: Record<string, number>;
  active: boolean;
  createdAt: string;
}

export interface PollCreateRequest {
  liveClassId: number;
  question: string;
  options: string[];
}

export interface PollVoteRequest {
  studentId: number;
  option: string;
}

export interface QuizSummary {
  quizId: number;
  title: string;
  totalMarks?: number;
  durationMinutes?: number;
  active?: boolean;
}

export interface LiveClassRecording {
  id: number;
  classId: number;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  durationSeconds?: number;
  createdAt: string;
  downloadUrl: string;
}

export interface LiveClassSummary {
  liveClassId: number;
  title: string;
  courseId: number;
  subjectId: number;
  teacherId: number;
  status: LiveClassStatus;
  scheduledTime: string;
  durationMinutes: number;
  isLive: boolean;
  pollCount: number;
  quizCount: number;
  activeQuizCount: number;
  startedMinutesAgo?: number | null;
}

export interface LiveClassDetailsResponse {
  summary: LiveClassSummary;
  title?: string | null;
  subjectId?: number | null;
  subjectName?: string | null;
  scheduledTime?: string | any;
  durationMinutes?: number | null;
  recordingDurationMinutes?: number | null;
  totalAttendance: number;
  presentCount: number;
  leftCount: number;
  absentCount: number;
  recordingCount: number;
  totalAttended?: number | null;
  attendancePercentage?: number | null;
}

export interface LiveKitTokenRequest {
  classId: number;
  roomId: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
}

export interface LiveKitTokenResponse {
  url: string;
  token: string;
  identity: string;
}

export interface LiveKitHealthResponse {
  url: string;
  host?: string;
  port?: number;
  reachable: boolean;
  message: string;
}

@Injectable({ providedIn: 'root' })
export class LiveSessionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api';

  getApiBaseUrl(): string {
    return this.baseUrl;
  }

  getAllClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes`, { params });
  }

  getLiveClassLookups(filters?: { teacherIds?: number[]; courseIds?: number[]; subjectIds?: number[] }): Observable<LiveClassLookups> {
    const params: Record<string, string | string[]> = {};
    if (filters?.teacherIds?.length) params['teacherIds'] = filters.teacherIds.map(String);
    if (filters?.courseIds?.length) params['courseIds'] = filters.courseIds.map(String);
    if (filters?.subjectIds?.length) params['subjectIds'] = filters.subjectIds.map(String);
    return this.http.get<LiveClassLookups>(`${this.baseUrl}/teacher/live-classes/lookups`, { params });
  }

  getUpcomingClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes/upcoming`, { params });
  }

  getOngoingClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes/ongoing`, { params });
  }

  getCompletedClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes/completed`, { params });
  }

  getClassById(id: number): Observable<LiveClass> {
    return this.http.get<LiveClass>(`${this.baseUrl}/live-classes/${id}`);
  }

  getLiveClassDetails(id: number): Observable<LiveClassDetailsResponse> {
    return this.http.get<LiveClassDetailsResponse>(`${this.baseUrl}/live-classes/${id}/details`);
  }

  getSessionSummaries(status?: LiveClassStatus): Observable<LiveClassSummary[]> {
    const params: Record<string, string> = {};
    if (status) params['status'] = status;
    return this.http.get<LiveClassSummary[]>(`${this.baseUrl}/teacher/live-classes/summaries`, { params });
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

  deleteClass(id: number): Observable<string> {
    return this.http.delete(`${this.baseUrl}/teacher/live-classes/${id}`, { responseType: 'text' }) as Observable<string>;
  }

  joinClassAsStudent(id: number, studentId: number): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.baseUrl}/student/live-classes/${id}/join`, {}, {
      params: { studentId: String(studentId) },
    });
  }

  startClass(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}/start`, {});
  }

  endClass(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}/end`, {});
  }

  markAttendance(payload: AttendanceRequest) {
    return this.http.post(`${this.baseUrl}/student/attendance/mark`, payload);
  }

  createPoll(payload: PollCreateRequest): Observable<Poll> {
    return this.http.post<Poll>(`${this.baseUrl}/polls/teacher`, payload);
  }

  votePoll(pollId: number, payload: PollVoteRequest): Observable<Poll> {
    return this.http.post<Poll>(`${this.baseUrl}/polls/student/${pollId}/vote`, payload);
  }

  closePoll(pollId: number): Observable<Poll> {
    return this.http.put<Poll>(`${this.baseUrl}/polls/teacher/${pollId}/close`, {});
  }

  getPollsByClass(liveClassId: number): Observable<Poll[]> {
    return this.http.get<Poll[]>(`${this.baseUrl}/polls/teacher/live-class/${liveClassId}`);
  }

  getQuizzesByClass(liveClassId: number): Observable<QuizSummary[]> {
    return this.http.get<QuizSummary[]>(`${this.baseUrl}/student/quizzes/active`, {
      params: { classId: String(liveClassId) },
    });
  }

  uploadRecording(liveClassId: number, file: Blob, durationSeconds?: number): Observable<LiveClassRecording> {
    const form = new FormData();
    form.append('file', file, `live-class-${liveClassId}-${Date.now()}.webm`);
    const query = durationSeconds && durationSeconds > 0 ? `?durationSeconds=${durationSeconds}` : '';
    return this.http.post<LiveClassRecording>(`${this.baseUrl}/teacher/live-classes/${liveClassId}/recordings${query}`, form);
  }

  listRecordings(liveClassId: number): Observable<LiveClassRecording[]> {
    return this.http.get<LiveClassRecording[]>(`${this.baseUrl}/student/live-classes/${liveClassId}/recordings`);
  }

  getLiveKitToken(payload: LiveKitTokenRequest): Observable<LiveKitTokenResponse> {
    const path = payload.role === 'teacher' ? 'teacher/livekit/token' : 'student/livekit/token';
    return this.http.get<LiveKitTokenResponse>(`${this.baseUrl}/${path}`, {
      params: {
        classId: String(payload.classId),
        roomId: payload.roomId,
        userId: payload.userId,
        userName: payload.userName,
      },
    });
  }

  getLiveKitHealth(): Observable<LiveKitHealthResponse> {
    return this.http.get<LiveKitHealthResponse>(`${this.baseUrl}/livekit/health`);
  }
}
