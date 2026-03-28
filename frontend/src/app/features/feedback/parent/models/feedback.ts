// ─── Enums ────────────────────────────────────────────────────────────────────

export type FeedbackType = 'TEST' | 'COURSE' | 'APPLICATION' | 'PARENT';

export type FeedbackStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'REJECTED';

export type FeedbackSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

/** Valid categories for PARENT feedback */
export type ParentFeedbackCategory =
  | 'STUDENT_PERFORMANCE'
  | 'COURSE'
  | 'APPLICATION'
  | 'OTHER';

// ─── Request payload (the JSON blob sent as the `data` part) ─────────────────

export interface ParentFeedbackPayload {
  category: ParentFeedbackCategory;
  studentId: number;
  rating?: number;           // required for STUDENT_PERFORMANCE & COURSE
  title?: string;            // required for APPLICATION & OTHER
  description: string;       // required for all
  severity?: FeedbackSeverity; // required for APPLICATION only
}

// ─── Response DTOs ────────────────────────────────────────────────────────────

export interface FeedbackSubmitResponse {
  id: number;
  feedbackType: FeedbackType;
  status: FeedbackStatus;
  referenceName: string | null;
  createdAt: string; // ISO 8601
}