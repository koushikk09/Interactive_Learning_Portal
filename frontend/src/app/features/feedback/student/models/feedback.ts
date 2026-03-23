// ── Enums ────────────────────────────────────────────────────────────────────

export type FeedbackType = 'TEST' | 'COURSE' | 'APPLICATION' | 'PARENT';
export type FeedbackSource = 'STUDENT' | 'PARENT';
export type FeedbackStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'REJECTED';
export type FeedbackSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type FeedbackCategory =
  | 'PAYMENT'
  | 'COURSE_ISSUES'
  | 'APPLICATION_FEEDBACK'
  | 'ATTENDANCE'
  | 'PERFORMANCE'
  | 'RESULTS'
  | 'OTHERS';

// ── Requests ─────────────────────────────────────────────────────────────────

export interface TestFeedbackRequest {
  rating: number;           // 1–5, required
  description?: string;     // max 2000 chars
}

export interface CourseFeedbackRequest {
  rating: number;           // 1–5, required
  description?: string;     // max 2000 chars
}

export interface ApplicationFeedbackRequest {
  category: FeedbackCategory;    // required
  title?: string;                // max 255
  description: string;           // required, max 3000
  severity?: FeedbackSeverity;   // default LOW
}

// ── Responses ────────────────────────────────────────────────────────────────

export interface FeedbackSubmitResponse {
  id: number;
  feedbackType: FeedbackType;
  status: FeedbackStatus;
  referenceName: string;
  createdAt: string;
}

export interface AttachmentDto {
  id: number;
  fileUrl: string;
  fileName: string;
  fileType: string;
}