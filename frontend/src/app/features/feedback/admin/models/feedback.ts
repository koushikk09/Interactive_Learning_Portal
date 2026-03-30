export type FeedbackType = 'TEST' | 'COURSE' | 'APPLICATION' | 'PARENT';
export type FeedbackSource = 'STUDENT' | 'PARENT';
export type FeedbackStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'REJECTED';
export type FeedbackSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type FeedbackCategory =
  | 'PAYMENT'
  | 'COURSE_ISSUES'
  | 'APPLICATION_FEEDBACK'
  | 'STUDENT_PERFORMANCE'
  | 'COURSE'
  | 'APPLICATION'
  | 'OTHER';

export interface AttachmentDto {
  id: number;
  fileUrl: string;
  fileName: string;
  fileType: string;
}

export interface AdminFeedbackResponse {
  id: number;
  feedbackType: FeedbackType;
  feedbackSource: FeedbackSource;
  status: FeedbackStatus;
  severity: FeedbackSeverity;
  category: FeedbackCategory | null;
  userId: number;
  studentId: number | null;
  parentId: number | null;
  referenceId: number | null;
  referenceName: string | null;
  title: string | null;
  description: string | null;
  rating: number | null;
  attachments: AttachmentDto[];
  createdAt: string;
  updatedAt: string;
}

export interface FeedbackFilters {
  type?: FeedbackType;
  source?: FeedbackSource;
  status?: FeedbackStatus;
  severity?: FeedbackSeverity;
}

export interface UpdateStatusRequest {
  status: FeedbackStatus;
}