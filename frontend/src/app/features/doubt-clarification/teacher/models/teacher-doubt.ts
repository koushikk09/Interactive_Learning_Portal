// src/app/features/doubt-clarification/teacher/models/teacher-doubt.ts

export type DoubtStatus = 'OPEN' | 'RESPONDED' | 'RESOLVED';

export interface DoubtAttachment {
  id: number;
  doubtId: number;
  responseId: number | null;
  fileName: string;
  fileUrl: string;   // complete path: /api/files/<uuid>.ext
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
  responses: DoubtResponse[] | null;
  createdAt: string;
  updatedAt: string;
}