export type LiveClassStatus = 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';

export interface LiveClass {
  id: number;
  courseId?: number | null;
  courseName?: string | null;
  subjectId?: number | null;
  subjectName?: string | null;
  topic?: string | null;
  teacherId: number;
  title: string;
  scheduledTime: string;
  durationMinutes: number;
  meetingLink?: string | null;
  allowRecording: boolean;
  status: LiveClassStatus;
  isLive?: boolean;
  recordingUrl?: string | null;
  recordingDurationMinutes?: number | null;
  totalAttended?: number;
  attendancePercentage?: number;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface Attendance {
  id: number;
  liveClassId?: number;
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

export interface ZegoTokenRequest {
  roomId: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
  effectiveTimeInSeconds?: number;
}

export interface ZegoTokenResponse {
  token: string;
}

export interface ZegoConfigResponse {
  appId: number;
  serverUrl: string;
}

export interface UserProfileResponse {
  id: number;
  fullName?: string;
  role?: string;
  teacherId?: number;
  studentId?: number;
}

// FIX: UserSession defined here AND re-exported from user.model to avoid split-brain
export interface UserSession {
  role: 'teacher' | 'student';
  userId: number;
  userName: string;
}
