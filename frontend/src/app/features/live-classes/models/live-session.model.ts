/**
 * Author: Renikunta Shivani
 * Description: Contains shared live class data models used across dashboards, rooms, recordings, and API calls.
 */
export type LiveClassStatus = 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';

// Main live class record used by the teacher and student live classes screens.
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

// Basic lookup item used in dropdowns and id-to-name mappings.
export interface LookupItem {
  id: number;
  name: string;
}

// Lookup collections used while creating, editing, and displaying live classes.
export interface LiveClassLookups {
  teachers: LookupItem[];
  courses: LookupItem[];
  subjects: LookupItem[];
}

// Attendance payload used when a student joins, leaves, or is marked absent for a class.
export interface AttendanceRequest {
  liveClassId: number;
  studentId: number;
  status: 'PRESENT' | 'LEFT' | 'ABSENT';
}

// Poll model used in the live room poll feature.
export interface Poll {
  id: number;
  liveClassId: number;
  question: string;
  options: string[];
  votes: Record<string, number>;
  active: boolean;
  createdAt: string;
}

// Request body used when a teacher creates a new live poll.
export interface PollCreateRequest {
  liveClassId: number;
  question: string;
  options: string[];
}

// Request body used when a student votes in a live poll.
export interface PollVoteRequest {
  studentId: number;
  option: string;
}

// Recording details returned for saved live class recordings.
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

// Request sent to the backend when generating a LiveKit room token.
export interface LiveKitTokenRequest {
  classId: number;
  roomId: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
}

// Response returned after requesting LiveKit connection details.
export interface LiveKitTokenResponse {
  url: string;
  token: string;
  identity: string;
}

// Health check response used before connecting to the LiveKit server.
export interface LiveKitHealthResponse {
  url: string;
  host?: string;
  port?: number;
  reachable: boolean;
  message: string;
}
