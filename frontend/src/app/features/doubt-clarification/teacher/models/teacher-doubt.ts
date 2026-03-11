export type DoubtStatus = 'OPEN' | 'RESPONDED' | 'RESOLVED';

export interface DoubtResponseAttachment {
  id: number;
  responseId: number;
  fileName: string;
  fileUrl: string;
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
  responderProfileImage?: string | null;
  responseText: string;
  relatedVideoId?: number | null;
  relatedTopicId?: number | null;
  isHelpful?: boolean | null;
  isRead: boolean;
  createdAt: string;
  updatedAt?: string;
  attachments?: DoubtResponseAttachment[];
}

export interface Doubt {
  id: number;
  studentId: number;
  studentName: string;
  subjectId: number;
  subjectName: string;
  title: string;
  questionText: string;
  status: DoubtStatus;
  resolved: boolean;
  createdAt: string;
  updatedAt: string;
  totalResponseCount: number;
  unreadResponseCount?: number;
  responses?: DoubtResponse[];
}