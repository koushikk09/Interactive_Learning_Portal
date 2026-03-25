/**
 * Author: Srujana
 *
 * Purpose: Notification Redirect Configuration Map
 * Description:
 * - Maps each notification type to its corresponding redirect behavior
 * - Defines:
 *    • User role (who should access it)
 *    • Route path (where to navigate)
 *    • Action label (UI button text)
 * - Used for dynamic navigation based on notification type
 */

import { NotificationType, UserRole } from '../models/notification.model';

/**
 * Purpose: Centralized mapping for notification redirection
 * Type:
 * - Partial<Record<NotificationType, Config>>
 * - Allows flexible mapping (not all types required)
 */
export const NOTIFICATION_REDIRECT_MAP: Partial<Record<
  NotificationType,
  { role: UserRole; path: string; actionLabel: string }
>> = {

  // -------------------- STUDENT --------------------

  LIVE_CLASS_SCHEDULED: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/live-class',
    actionLabel: 'Join Class'
  },

  TEACHER_REPLIED_TO_DOUBT: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/doubt-response',
    actionLabel: 'View Reply'
  },

  STUDENT_INACTIVE: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/activity',
    actionLabel: 'Resume Learning'
  },

  EXAM_SCHEDULED: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/exams',
    actionLabel: 'View Exam'
  },

  NEW_COURSE_AVAILABLE: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/courses',
    actionLabel: 'Explore Course'
  },

  TEST_RESULTS_PUBLISHED: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/results',
    actionLabel: 'View Results'
  },

  PAYMENT_SUCCESSFUL: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/payments',
    actionLabel: 'View Receipt'
  },

  MISSED_LIVE_CLASS: {
    role: 'STUDENT',
    path: '/notifications/dummy/student/live-class',
    actionLabel: 'Watch Recording'
  },

  // -------------------- PARENT --------------------

  LATEST_TEST_RESULT_AVAILABLE: {
    role: 'PARENT',
    path: '/notifications/dummy/parent/results',
    actionLabel: 'View Result'
  },

  STUDENT_INACTIVITY_ALERT: {
    role: 'PARENT',
    path: '/notifications/dummy/parent/activity',
    actionLabel: 'View Activity'
  },

  // -------------------- TEACHER --------------------

  STUDENT_RAISED_DOUBT: {
    role: 'TEACHER',
    path: '/notifications/dummy/teacher/doubts',
    actionLabel: 'Answer Doubt'
  },

  TEST_RESULTS_PUBLISHED_ALL: {
    role: 'TEACHER',
    path: '/notifications/dummy/teacher/results',
    actionLabel: 'View Results'
  },

  STUDENT_REPORT_AVAILABLE: {
    role: 'TEACHER',
    path: '/notifications/dummy/teacher/report',
    actionLabel: 'View Report'
  },

  // -------------------- ADMIN --------------------

  EXAM_RESULTS_PUBLISHED: {
    role: 'ADMIN',
    path: '/notifications/dummy/admin/results',
    actionLabel: 'Review Results'
  },

  TEACHER_PERFORMANCE_REPORT: {
    role: 'ADMIN',
    path: '/notifications/dummy/admin/performance',
    actionLabel: 'View Report'
  },

  FEE_PAYMENT_RECEIVED: {
    role: 'ADMIN',
    path: '/notifications/dummy/admin/payments',
    actionLabel: 'View Payment'
  },

  NEW_USER_REGISTRATION: {
    role: 'ADMIN',
    path: '/notifications/dummy/admin/users',
    actionLabel: 'Review User'
  },

  // -------------------- COMMON --------------------

  PASSWORD_CHANGED: {
    role: 'STUDENT', // Default role (can be extended for multi-role support)
    path: '/notifications/dummy/common/security',
    actionLabel: 'View Security'
  },

  FEEDBACK_SUBMITTED: {
    role: 'STUDENT',
    path: '/notifications/dummy/common/feedback',
    actionLabel: 'View Feedback'
  }
};