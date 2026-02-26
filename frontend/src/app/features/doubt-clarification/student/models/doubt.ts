export interface Attachment {
  id: number;
  doubtId: number;
  fileUrl: string;
  fileType: string;
  fileSizeKb: number;
  uploadedByStudent: boolean;
  createdAt: string;
}

export interface ResponseModel {
  id: number;
  doubtId: number;
  teacherId: number;
  teacherName: string;
  teacherProfileImage?: string | null;
  responseText: string;
  relatedVideoId?: number | null;
  relatedTopicId?: number | null;
  isHelpful?: boolean | null;
  isRead: boolean;
  createdAt: string;
  updatedAt?: string;
}

export type DoubtStatus = 'OPEN' | 'RESPONDED' | 'RESOLVED';

export interface Doubt {
  id: number;
  studentId: number;
  studentName: string;

  courseId?: number | null;
  courseTitle?: string | null;

  subjectId: number;
  subjectName: string;

  chapterId?: number | null;
  topicId?: number | null;

  title: string;
  questionText: string;

  status: DoubtStatus;
  resolved: boolean;
  resolvedAt?: string | null;

  createdAt: string;
  updatedAt: string;

  attachments: Attachment[];
  responses: ResponseModel[];

  unreadResponseCount: number;
  totalResponseCount: number;
}