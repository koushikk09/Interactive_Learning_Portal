/**
 * Author: Srujana
 *
 * Purpose: Notification Data Models
 * Description:
 * - Defines types and interfaces used across the notification system
 * - Ensures type safety and consistency in data handling
 * - Used in components, services, and API integration
 */

/**
 * Purpose: Defines all supported user roles in the system
 */
export type UserRole =
  | 'STUDENT'
  | 'PARENT'
  | 'TEACHER'
  | 'ADMIN';

/**
 * Purpose: Defines all possible notification types
 * Description:
 * - Categorized based on user roles
 * - Used for icon mapping, routing, and UI logic
 */
export type NotificationType =

  // -------------------- STUDENT --------------------
  | 'LIVE_CLASS_SCHEDULED'
  | 'TEACHER_REPLIED_TO_DOUBT'
  | 'STUDENT_INACTIVE'
  | 'EXAM_SCHEDULED'
  | 'NEW_COURSE_AVAILABLE'
  | 'TEST_RESULTS_PUBLISHED'
  | 'PAYMENT_SUCCESSFUL'
  | 'MISSED_LIVE_CLASS'

  // -------------------- PARENT --------------------
  | 'LATEST_TEST_RESULT_AVAILABLE'
  | 'STUDENT_INACTIVITY_ALERT'
  | 'MISSED_LIVE_CLASS'

  // -------------------- TEACHER --------------------
  | 'STUDENT_RAISED_DOUBT'
  | 'TEST_RESULTS_PUBLISHED_ALL'
  | 'STUDENT_REPORT_AVAILABLE'

  // -------------------- ADMIN --------------------
  | 'EXAM_RESULTS_PUBLISHED'
  | 'TEACHER_PERFORMANCE_REPORT'
  | 'FEE_PAYMENT_RECEIVED'
  | 'NEW_USER_REGISTRATION'

  // -------------------- COMMON --------------------
  | 'PASSWORD_CHANGED'
  | 'FEEDBACK_SUBMITTED';

/**
 * Purpose: Additional metadata associated with a notification
 * Description:
 * - Stores dynamic key-value data
 * - Can include IDs, types, or any contextual information
 */
export interface NotificationMetadata {
  entityId?: string;
  entityType?: string;

  // Allows flexible additional fields
  [key: string]: unknown;
}

/**
 * Purpose: Represents a single notification object
 * Description:
 * - Core data model used across UI and backend
 */
export interface Notification {
  id: string;                 // Unique identifier
  title: string;              // Notification title
  message: string;            // Detailed message
  type: NotificationType;     // Type of notification
  role: UserRole;             // Target user role
  read: boolean;              // Read/unread status
  redirectUrl?: string | null; // Optional redirect URL
  metadata?: NotificationMetadata; // Additional contextual data
  createdAt: string;          // Timestamp (ISO format)
  updatedAt?: string;         // Optional last updated timestamp
}

/**
 * Purpose: Paginated notification response
 * Description:
 * - Used when fetching notifications from backend APIs
 */
export interface NotificationPage {
  content: Notification[]; // List of notifications
  page: number;            // Current page number
  size: number;            // Page size
  totalElements: number;   // Total number of notifications
  totalPages: number;      // Total pages available
}