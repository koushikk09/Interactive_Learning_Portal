// src/app/features/doubt-clarification/student/models/doubt.ts
//author : Pavan Kuamr Jonnada
// This file defines the TypeScript interfaces for the student's doubt clarification feature. It includes the structure of doubts, responses, attachments, and subject-related DTOs as returned by the backend API. These models are used throughout the student doubt components and services to ensure type safety and consistency with the API contract.
export type DoubtStatus = 'OPEN' | 'RESPONDED' | 'RESOLVED';

/**
 * Unified attachment DTO — matches backend AttachmentDTO.
 * responseId === null  → question-level attachment
 * responseId !== null  → response-level attachment
 */
export interface DoubtAttachment {
  id: number;
  doubtId: number;
  responseId: number | null;
  fileName: string;
  fileUrl: string;   // already a full path: /api/files/<uuid>.ext
  fileType: string;
  fileSizeKb: number;
  createdAt: string;
}

export interface DoubtResponse {
  id: number;
  doubtId: number;
  responderId: number;
  responderName: string;
  responderRole: 'TEACHER' | 'STUDENT';
  responderImageUrl?: string | null;
  responseText: string;
  relatedVideoId?: number | null;
  relatedTopicId?: number | null;
  isHelpful?: boolean | null;
  isRead: boolean;
  attachments: DoubtAttachment[];
  createdAt: string;
  updatedAt?: string;
}

export interface Doubt {
  id: number;
  studentId: number;
  studentName: string;
  studentImageUrl?: string | null;
  subjectId: number;
  subjectName: string;
  chapterId?: number | null;
  topicId?: number | null;
  title: string;
  questionText: string;
  status: DoubtStatus;
  resolved: boolean;
  resolvedAt?: string | null;
  attachments: DoubtAttachment[];
  responses: DoubtResponse[] | null;   // null on list endpoints; populated on GET /{id}
  createdAt: string;
  updatedAt: string;
}

/**
 * Used for the subject selector dropdown (deduplicated by name).
 * GET /api/doubts/my/subject-dropdown
 */
export interface SubjectDropdownEntry {
  subjectName: string;
  subjectIds: number[];
  unreadCount: number;
}

/**
 * Used for notification badges (one entry per subjectId).
 * GET /api/doubts/my/accessible-subjects
 */
export interface SubjectWithUnread {
  subjectId: number;
  subjectName: string;
  unreadCount: number;
}