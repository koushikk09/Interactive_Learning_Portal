/**
 * Author: Renikunta Shivani
 * Description: Handles all live class API calls used by dashboards, live rooms, details pages, and recordings.
 */
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type LiveClassStatus = 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';

// Main live class model returned by the live classes backend.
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

// Lookup item used to map ids to readable names in forms and dashboards.
export interface LookupItem {
  id: number;
  name: string;
}

// Lookup collections needed for teacher and student live class screens.
export interface LiveClassLookups {
  teachers: LookupItem[];
  courses: LookupItem[];
  subjects: LookupItem[];
}

// Attendance request body used when a student joins or leaves a class.
export interface AttendanceRequest {
  liveClassId: number;
  studentId: number;
  status: 'PRESENT' | 'LEFT' | 'ABSENT';
}

// Live poll model used by the room poll feature.
export interface Poll {
  id: number;
  liveClassId: number;
  question: string;
  options: string[];
  votes: Record<string, number>;
  active: boolean;
  createdAt: string;
}

// Request body for creating a live poll.
export interface PollCreateRequest {
  liveClassId: number;
  question: string;
  options: string[];
}

// Request body for voting in a live poll.
export interface PollVoteRequest {
  studentId?: number;
  option: string;
}

// Quiz summary shown inside class listings and room actions.
export interface QuizSummary {
  quizId: number;
  title: string;
  totalMarks?: number;
  durationMinutes?: number;
  active?: boolean;
}

// Recording details returned after a live session recording is saved.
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

// Summary details used in teacher analytics and list views.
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

// Detailed response used for teacher completed-session analytics.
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

// Request body for obtaining a LiveKit room token.
export interface LiveKitTokenRequest {
  classId: number;
  roomId: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
}

// Response returned after requesting a LiveKit room token.
export interface LiveKitTokenResponse {
  url: string;
  token: string;
  identity: string;
}

// Response used to show whether the LiveKit server is reachable.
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

  /**
   * Purpose: Returns the configured backend API base url for helper methods that need the origin.
   * Inputs: None.
   * Output: Returns the live classes API base url string.
   */
  getApiBaseUrl(): string {
    return this.baseUrl;
  }

  /**
   * Purpose: Loads paged live classes for the general class listing feature.
   * Inputs: page - Page number, size - Page size, studentId - Optional student filter.
   * Output: Returns an observable with live class records.
   */
  getAllClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes`, { params });
  }

  /**
   * Purpose: Loads lookup values used in forms and dashboards.
   * Inputs: filters - Optional teacher, course, and subject id filters.
   * Output: Returns an observable with lookup collections.
   */
  getLiveClassLookups(
    filters?: { teacherIds?: number[]; courseIds?: number[]; subjectIds?: number[] },
    role: 'teacher' | 'student' = 'teacher',
  ): Observable<LiveClassLookups> {
    const params: Record<string, string | string[]> = {};
    if (filters?.teacherIds?.length) params['teacherIds'] = filters.teacherIds.map(String);
    if (filters?.courseIds?.length) params['courseIds'] = filters.courseIds.map(String);
    if (filters?.subjectIds?.length) params['subjectIds'] = filters.subjectIds.map(String);
    return this.http.get<LiveClassLookups>(`${this.baseUrl}/${role}/live-classes/lookups`, { params });
  }

  /**
   * Purpose: Loads upcoming live classes for dashboards.
   * Inputs: page - Page number, size - Page size, studentId - Optional student filter.
   * Output: Returns an observable with upcoming live class records.
   */
  getUpcomingClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes/upcoming`, { params });
  }

  /**
   * Purpose: Loads ongoing live classes for dashboards.
   * Inputs: page - Page number, size - Page size, studentId - Optional student filter.
   * Output: Returns an observable with ongoing live class records.
   */
  getOngoingClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes/ongoing`, { params });
  }

  /**
   * Purpose: Loads completed live classes for dashboards and recording screens.
   * Inputs: page - Page number, size - Page size, studentId - Optional student filter.
   * Output: Returns an observable with completed live class records.
   */
  getCompletedClasses(page = 0, size = 5, studentId?: number): Observable<LiveClass[]> {
    const params: Record<string, string> = { page: String(page), size: String(size) };
    if (studentId && studentId > 0) params['studentId'] = String(studentId);
    return this.http.get<LiveClass[]>(`${this.baseUrl}/live-classes/completed`, { params });
  }

  /**
   * Purpose: Loads one live class by id.
   * Inputs: id - Live class id.
   * Output: Returns an observable with the live class details.
   */
  getClassById(id: number): Observable<LiveClass> {
    return this.http.get<LiveClass>(`${this.baseUrl}/live-classes/${id}`);
  }

  /**
   * Purpose: Loads detailed analytics for a completed live class.
   * Inputs: id - Live class id.
   * Output: Returns an observable with the detailed analytics response.
   */
  getLiveClassDetails(id: number): Observable<LiveClassDetailsResponse> {
    return this.http.get<LiveClassDetailsResponse>(`${this.baseUrl}/live-classes/${id}/details`);
  }

  /**
   * Purpose: Loads teacher-facing session summary records.
   * Inputs: status - Optional live class status filter.
   * Output: Returns an observable with session summary items.
   */
  getSessionSummaries(status?: LiveClassStatus): Observable<LiveClassSummary[]> {
    const params: Record<string, string> = {};
    if (status) params['status'] = status;
    return this.http.get<LiveClassSummary[]>(`${this.baseUrl}/teacher/live-classes/summaries`, { params });
  }

  /**
   * Purpose: Creates an instant live class from teacher dashboard actions.
   * Inputs: payload - Partial live class data for the new instant session.
   * Output: Returns an observable with the created live class.
   */
  createInstantClass(payload: Partial<LiveClass>): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.baseUrl}/teacher/live-classes/instant`, payload);
  }

  /**
   * Purpose: Creates a scheduled live class.
   * Inputs: payload - Partial live class data for the scheduled session.
   * Output: Returns an observable with the created live class.
   */
  scheduleClass(payload: Partial<LiveClass>): Observable<LiveClass> {
    return this.http.post<LiveClass>(`${this.baseUrl}/teacher/live-classes/schedule`, payload);
  }

  /**
   * Purpose: Updates an existing live class.
   * Inputs: id - Live class id, payload - Fields to update.
   * Output: Returns an observable with the updated live class.
   */
  updateClass(id: number, payload: Partial<LiveClass>): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}`, payload);
  }

  /**
   * Purpose: Deletes an existing live class.
   * Inputs: id - Live class id.
   * Output: Returns an observable with the backend response text.
   */
  deleteClass(id: number): Observable<string> {
    return this.http.put(`${this.baseUrl}/teacher/live-classes/${id}`, { delete: true }, {
      responseType: 'text',
    }) as Observable<string>;
  }

  /**
   * Purpose: Marks a student as joining a live class.
   * Inputs: id - Live class id, studentId - Student id.
   * Output: Returns an observable with the joined live class.
   */
  joinClassAsStudent(id: number, studentId?: number): Observable<LiveClass> {
    const params: Record<string, string> = {};
    if (studentId && studentId > 0) {
      params['studentId'] = String(studentId);
    }
    return this.http.post<LiveClass>(`${this.baseUrl}/student/live-classes/${id}/join`, {}, { params });
  }

  /**
   * Purpose: Marks a student as leaving a live class.
   * Inputs: id - Live class id, studentId - Student id.
   * Output: Returns an observable with the updated live class.
   */
  leaveClassAsStudent(id: number, studentId?: number): Observable<LiveClass> {
    const params: Record<string, string> = {};
    if (studentId && studentId > 0) {
      params['studentId'] = String(studentId);
    }
    return this.http.post<LiveClass>(`${this.baseUrl}/student/live-classes/${id}/leave`, {}, { params });
  }

  /**
   * Purpose: Starts a live class broadcast from the teacher dashboard or room.
   * Inputs: id - Live class id.
   * Output: Returns an observable with the updated live class.
   */
  startClass(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}/start`, {});
  }

  /**
   * Purpose: Ends an active live class.
   * Inputs: id - Live class id.
   * Output: Returns an observable with the updated live class.
   */
  endClass(id: number): Observable<LiveClass> {
    return this.http.put<LiveClass>(`${this.baseUrl}/teacher/live-classes/${id}/end`, {});
  }

  /**
   * Purpose: Sends attendance status updates for a student.
   * Inputs: payload - Attendance details for the live class.
   * Output: Returns an observable with the backend response.
   */
  markAttendance(payload: AttendanceRequest) {
    return this.http.post(`${this.baseUrl}/student/attendance/mark`, payload);
  }

  /**
   * Purpose: Creates a new live poll in the room.
   * Inputs: payload - Poll question and options.
   * Output: Returns an observable with the created poll.
   */
  createPoll(payload: PollCreateRequest): Observable<Poll> {
    return this.http.post<Poll>(`${this.baseUrl}/polls/teacher`, payload);
  }

  /**
   * Purpose: Submits a student's vote for a live poll.
   * Inputs: pollId - Poll id, payload - Student vote details.
   * Output: Returns an observable with the updated poll.
   */
  votePoll(pollId: number, payload: PollVoteRequest): Observable<Poll> {
    return this.http.post<Poll>(`${this.baseUrl}/polls/student/${pollId}/vote`, payload);
  }

  /**
   * Purpose: Closes an active poll.
   * Inputs: pollId - Poll id.
   * Output: Returns an observable with the updated poll.
   */
  closePoll(pollId: number): Observable<Poll> {
    return this.http.put<Poll>(`${this.baseUrl}/polls/teacher/${pollId}/close`, {});
  }

  /**
   * Purpose: Loads all polls for a live class.
   * Inputs: liveClassId - Live class id.
   * Output: Returns an observable with poll records.
   */
  getPollsByClass(liveClassId: number, role: 'teacher' | 'student' = 'teacher'): Observable<Poll[]> {
    return this.http.get<Poll[]>(`${this.baseUrl}/polls/${role}/live-class/${liveClassId}`);
  }

  /**
   * Purpose: Loads active quizzes linked to a live class.
   * Inputs: liveClassId - Live class id.
   * Output: Returns an observable with quiz summary records.
   */
  getQuizzesByClass(liveClassId: number): Observable<QuizSummary[]> {
    return this.http.get<QuizSummary[]>(`${this.baseUrl}/student/quizzes/active`, {
      params: { classId: String(liveClassId) },
    });
  }

  /**
   * Purpose: Uploads a recorded live class video file.
   * Inputs: liveClassId - Live class id, file - Recording blob, durationSeconds - Optional duration.
   * Output: Returns an observable with the saved recording details.
   */
  uploadRecording(liveClassId: number, file: Blob, durationSeconds?: number): Observable<LiveClassRecording> {
    const form = new FormData();
    // Use a predictable file name so saved recordings stay easy to identify.
    form.append('file', file, `live-class-${liveClassId}-${Date.now()}.webm`);
    const query = durationSeconds && durationSeconds > 0 ? `?durationSeconds=${durationSeconds}` : '';
    return this.http.post<LiveClassRecording>(`${this.baseUrl}/teacher/live-classes/${liveClassId}/recordings${query}`, form);
  }

  /**
   * Purpose: Loads recordings available for a live class.
   * Inputs: liveClassId - Live class id.
   * Output: Returns an observable with recording records.
   */
  listRecordings(liveClassId: number): Observable<LiveClassRecording[]> {
    return this.http.get<LiveClassRecording[]>(`${this.baseUrl}/student/live-classes/${liveClassId}/recordings`);
  }

  /**
   * Purpose: Requests LiveKit connection details before opening the room.
   * Inputs: payload - Room and user details for token creation.
   * Output: Returns an observable with the LiveKit token response.
   */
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

  /**
   * Purpose: Checks whether the LiveKit server is available before joining the room.
   * Inputs: None.
   * Output: Returns an observable with the health status response.
   */
  getLiveKitHealth(): Observable<LiveKitHealthResponse> {
    return this.http.get<LiveKitHealthResponse>(`${this.baseUrl}/livekit/health`);
  }
}
