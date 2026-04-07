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
    path: '/student/live-sessions',
    actionLabel: 'Join Class'
  },

  TEACHER_REPLIED_TO_DOUBT: {
    role: 'STUDENT',
    path: '/student/doubts',
    actionLabel: 'View Reply'
  },

  STUDENT_INACTIVE: {
    role: 'STUDENT',
    path: '/student/dashboard',
    actionLabel: 'Resume Learning'
  },

  EXAM_SCHEDULED: {
    role: 'STUDENT',
    path: '/student/test-generator',
    actionLabel: 'View Exam'
  },

  NEW_COURSE_AVAILABLE: {
    role: 'STUDENT',
    path: '/student/buy-courses',
    actionLabel: 'Explore Course'
  },

  TEST_RESULTS_PUBLISHED: {
    role: 'STUDENT',
    path: '/student/analytics/test-report/',
    actionLabel: 'View Results'
  },

  PAYMENT_SUCCESSFUL: {
    role: 'STUDENT',
    path: '/student/dashboard',
    actionLabel: 'View Receipt'
  },

  MISSED_LIVE_CLASS: {
    role: 'STUDENT',
    path: '/student/live-sessions',
    actionLabel: 'Watch Recording'
  },

  // -------------------- PARENT --------------------

  LATEST_TEST_RESULT_AVAILABLE: {
    role: 'PARENT',
    path: '/parent/analytics/test-report/',
    actionLabel: 'View Result'
  },

  STUDENT_INACTIVITY_ALERT: {
    role: 'PARENT',
    path: '/parent/dashboard',
    actionLabel: 'View Activity'
  },

  // -------------------- TEACHER --------------------

  STUDENT_RAISED_DOUBT: {
    role: 'TEACHER',
    path: '/instructor/doubts',
    actionLabel: 'Answer Doubt'
  },

  TEST_RESULTS_PUBLISHED_ALL: {
    role: 'TEACHER',
    path: '/instructor/dashboard',
    actionLabel: 'View Results'
  },

  STUDENT_REPORT_AVAILABLE: {
    role: 'TEACHER',
    path: '/instructor/dashboard',
    actionLabel: 'View Report'
  },

  // -------------------- ADMIN --------------------

  EXAM_RESULTS_PUBLISHED: {
    role: 'ADMIN',
    path: '/admin/dashboard',
    actionLabel: 'Review Results'
  },

  TEACHER_PERFORMANCE_REPORT: {
    role: 'ADMIN',
    path: '/admin/dashboard',
    actionLabel: 'View Report'
  },

  FEE_PAYMENT_RECEIVED: {
    role: 'ADMIN',
    path: '/admin/dashboard',
    actionLabel: 'View Payment'
  },

  NEW_USER_REGISTRATION: {
    role: 'ADMIN',
    path: '/admin/dashboard',
    actionLabel: 'Review User'
  },

  // -------------------- COMMON --------------------

  PASSWORD_CHANGED: {
    role: 'STUDENT',
    path: '/student/profile',
    actionLabel: 'View Security'
  },

  FEEDBACK_SUBMITTED: {
    role: 'STUDENT',
    path: '/student/feedback',
    actionLabel: 'View Feedback'
  }
};