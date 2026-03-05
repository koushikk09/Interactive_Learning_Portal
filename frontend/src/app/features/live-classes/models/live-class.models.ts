// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
export type LiveClassStatus = 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';
export type AttendanceStatus = 'PRESENT' | 'LEFT' | 'ABSENT';

export interface LiveClass {
  id: number;
  courseId: number;
  subjectId: number;
  teacherId: number;
  title: string;
  scheduledTime: string;
  durationMinutes: number;
  meetingLink?: string;
  allowRecording: boolean;
  status: LiveClassStatus;
  isLive?: boolean;
  recordingUrl?: string;
  recordingDurationMinutes?: number;
  totalAttended?: number;
  attendancePercentage?: number;
}

export interface CreateLiveClassRequest {
  courseId: number;
  subjectId: number;
  teacherId: number;
  title: string;
  scheduledTime?: string;
  durationMinutes: number;
  allowRecording: boolean;
}

export interface LiveClassCountsResponse {
  liveClassId: number;
  pollCount: number;
  quizCount: number;
  activeQuizCount: number;
}

export interface LiveClassSummaryResponse {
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
  startedMinutesAgo?: number;
}

export interface LiveClassDetailsResponse {
  summary: LiveClassSummaryResponse;
  totalAttendance: number;
  presentCount: number;
  leftCount: number;
  absentCount: number;
  recordingCount: number;
  totalAttended?: number;
  attendancePercentage?: number;
}

export interface AttendanceRequest {
  liveClassId: number;
  studentId: number;
  status?: AttendanceStatus;
}

export interface Attendance {
  id: number;
  liveClass: LiveClass;
  studentId: number;
  status: AttendanceStatus;
}

export interface AttendanceReportResponse {
  liveClassId: number;
  totalStudents: number;
  present: number;
  left: number;
  absent: number;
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

export interface PollResponse {
  id: number;
  liveClassId: number;
  question: string;
  options: string[];
  votes: Record<string, number>;
  active: boolean;
  createdAt: string;
}

export interface CreateQuizRequest {
  classId: number;
  teacherId: number;
  title: string;
  totalMarks: number;
  durationMinutes: number;
}

export interface Quiz {
  quizId: number;
  classId: number;
  teacherId: number;
  title: string;
  totalMarks: number;
  durationMinutes: number;
  isActive: boolean;
  liveClassEnded: boolean;
  createdAt: string;
}

export interface AddQuestionRequest {
  questionText: string;
  questionType: string;
  marks: number;
  options: QuizOptionRequest[];
}

export interface QuizOptionRequest {
  optionText: string;
  isCorrect: boolean;
}

export interface QuizQuestion {
  questionId: number;
  quizId: number;
  questionText: string;
  questionType: string;
  marks: number;
}

export interface QuizResponse {
  quizId: number;
  title: string;
  totalMarks: number;
  durationMinutes: number;
  active: boolean;
}

export interface OptionResponse {
  optionId: number;
  optionText: string;
}

export interface QuestionResponse {
  questionId: number;
  questionText: string;
  questionType: string;
  marks: number;
  options: OptionResponse[];
}

export interface QuizAttempt {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string | null;
  startedAt: string;
}

export interface SubmitQuizRequest {
  answers: Array<{
    questionId: number;
    selectedOptionId: number;
  }>;
}

export interface QuizResultResponse {
  attemptId: number;
  quizId: number;
  studentId: number;
  score: number;
  submittedAt: string;
}

export interface LiveClassRecordingResponse {
  id: number;
  classId: number;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  durationSeconds?: number;
  createdAt: string;
  downloadUrl: string;
}

export interface SocketOutbound<TPayload = unknown> {
  event: string;
  payload: TPayload;
}

export interface SocketInbound<TPayload = unknown> {
  event: string;
  payload: TPayload;
}

export interface ChatMessage {
  id: string;
  userName: string;
  text: string;
  at: number;
}

