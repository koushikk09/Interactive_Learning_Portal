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

export interface ZegoRoomAccessRequest {
  classId: number;
  roomId: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
}

export interface ZegoRoomAccessResponse {
  appId: number;
  serverUrl: string;
  roomId: string;
  streamId: string;
  token: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
  expiresAt: string;
  roomConfig: {
    token: string;
    isUserStatusNotify: boolean;
    maxMemberCount: number;
  };
}

export interface ZegoHealthResponse {
  serverUrl: string;
  configured: boolean;
  message: string;
}
