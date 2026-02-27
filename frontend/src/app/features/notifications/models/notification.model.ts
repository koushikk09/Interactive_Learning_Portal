export type UserRole =
  | 'STUDENT'
  | 'PARENT'
  | 'TEACHER'
  | 'ADMIN';

export type NotificationType =
  // Student
  | 'LIVE_CLASS_SCHEDULED'
  | 'TEACHER_REPLIED_TO_DOUBT'
  | 'STUDENT_INACTIVE'
  | 'EXAM_SCHEDULED'
  | 'NEW_COURSE_AVAILABLE'
  | 'TEST_RESULTS_PUBLISHED'
  | 'PAYMENT_SUCCESSFUL'
  | 'MISSED_LIVE_CLASS'

  // Parent
  | 'LATEST_TEST_RESULT_AVAILABLE'
  | 'STUDENT_INACTIVITY_ALERT'

  // Teacher
  | 'STUDENT_RAISED_DOUBT'
  | 'TEST_RESULTS_PUBLISHED_ALL'
  | 'STUDENT_REPORT_AVAILABLE'

  // Admin
  | 'EXAM_RESULTS_PUBLISHED'
  | 'TEACHER_PERFORMANCE_REPORT'
  | 'FEE_PAYMENT_RECEIVED'
  | 'NEW_USER_REGISTRATION'

  // Common
  | 'PASSWORD_CHANGED'
  | 'FEEDBACK_SUBMITTED';

export interface NotificationMetadata {
  entityId?: string;
  entityType?: string;
  [key: string]: unknown;
}

export interface Notification {
  id: string;
  title: string;
  message: string;
  type: NotificationType;
  role: UserRole;
  read: boolean;
  redirectUrl?: string | null;
  metadata?: NotificationMetadata;
  createdAt: string; // ISO string
  updatedAt?: string;
}

export interface NotificationPage {
  content: Notification[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}