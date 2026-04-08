/**
 * Author: Srujana
 *
 * Purpose: Notification Item Component (Single Notification Logic)
 * Description:
 * - Represents a single notification item
 * - Handles dynamic icon and color based on notification type
 * - Formats time (e.g., "5m ago", "2h ago")
 * - Emits actions (read, delete, redirect)
 * - Prevents event bubbling for nested click actions
 */

import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  Output
} from '@angular/core';
import { CommonModule } from '@angular/common';
import type { Notification } from '../../models/notification.model';
import { NotificationType } from '../../models/notification.model';

@Component({
  selector: 'app-notification-item',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notification-item.html',
  changeDetection: ChangeDetectionStrategy.OnPush // Purpose: Optimized change detection for performance
})
export class NotificationItem {

  /**
   * Purpose: Input notification data
   * - Required input from parent component
   */
  @Input({ required: true }) notification!: Notification;

  /**
   * Purpose: Emit event when notification is marked as read
   */
  @Output() read = new EventEmitter<string>();

  /**
   * Purpose: Emit event when notification is deleted
   */
  @Output() deleteNotification = new EventEmitter<string>();

  /**
   * Purpose: Emit redirect URL when notification is clicked
   */
  @Output() redirect = new EventEmitter<string>();

  /**
   * Purpose: Get icon type based on notification type
   * Returns: string identifier for icon rendering
   */
  getIcon(type: NotificationType): string {
    switch (type) {
      case 'LIVE_CLASS_SCHEDULED':
      case 'MISSED_LIVE_CLASS':
        return 'video';

      case 'PAYMENT_SUCCESSFUL':
      case 'FEE_PAYMENT_RECEIVED':
        return 'credit-card';

      case 'EXAM_SCHEDULED':
      case 'EXAM_RESULTS_PUBLISHED':
        return 'calendar';

      case 'TEST_RESULTS_PUBLISHED':
      case 'LATEST_TEST_RESULT_AVAILABLE':
      case 'TEST_RESULTS_PUBLISHED_ALL':
        return 'award';

      case 'STUDENT_RAISED_DOUBT':
      case 'TEACHER_REPLIED_TO_DOUBT':
        return 'chat';

      case 'STUDENT_INACTIVE':
      case 'STUDENT_INACTIVITY_ALERT':
        return 'user-x';

      case 'NEW_USER_REGISTRATION':
        return 'user-plus';

      case 'NEW_COURSE_AVAILABLE':
      case 'STUDENT_REPORT_AVAILABLE':
      case 'TEACHER_PERFORMANCE_REPORT':
        return 'book';

      case 'PASSWORD_CHANGED':
        return 'lock';

      case 'FEEDBACK_SUBMITTED':
        return 'thumbs-up';

      default:
        return 'bell';
    }
  }

  /**
   * Purpose: Get background + text color based on notification type
   * Returns: Tailwind CSS class string
   */
  getIconColor(type: NotificationType): string {
    switch (type) {
      case 'PAYMENT_SUCCESSFUL':
      case 'FEE_PAYMENT_RECEIVED':
        return 'bg-green-50 text-green-600';

      case 'LIVE_CLASS_SCHEDULED':
      case 'MISSED_LIVE_CLASS':
        return 'bg-purple-50 text-purple-600';

      case 'EXAM_SCHEDULED':
      case 'TEST_RESULTS_PUBLISHED':
      case 'EXAM_RESULTS_PUBLISHED':
      case 'LATEST_TEST_RESULT_AVAILABLE':
      case 'TEST_RESULTS_PUBLISHED_ALL':
        return 'bg-blue-50 text-blue-600';

      case 'STUDENT_RAISED_DOUBT':
      case 'TEACHER_REPLIED_TO_DOUBT':
        return 'bg-yellow-50 text-yellow-600';

      case 'STUDENT_INACTIVE':
      case 'STUDENT_INACTIVITY_ALERT':
        return 'bg-orange-50 text-orange-600';

      case 'NEW_COURSE_AVAILABLE':
      case 'STUDENT_REPORT_AVAILABLE':
      case 'TEACHER_PERFORMANCE_REPORT':
        return 'bg-indigo-50 text-indigo-600';

      case 'NEW_USER_REGISTRATION':
      case 'FEEDBACK_SUBMITTED':
        return 'bg-teal-50 text-teal-600';

      case 'PASSWORD_CHANGED':
        return 'bg-gray-100 text-gray-700';

      default:
        return 'bg-gray-100 text-blue-600';
    }
  }

  /**
   * Purpose: Convert timestamp into relative time (e.g., "5m ago")
   * Logic:
   * - Calculates difference between current time and notification time
   * - Returns formatted string in seconds, minutes, hours, or days
   */
  getTimeAgo(date: string) {
    const now = new Date().getTime();
    const past = new Date(date).getTime();
    const diff = Math.floor((now - past) / 1000);

    if (diff < 60) return `${diff}s ago`;
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return `${Math.floor(diff / 86400)}d ago`;
  }

  /**
   * Purpose: Mark notification as read
   * Logic:
   * - Prevents parent click event (redirect)
   * - Emits read event if not already read
   */
  markAsRead(event: Event) {
    event.stopPropagation();
    if (!this.notification.read) {
      this.read.emit(this.notification.id);
    }
  }

  /**
   * Purpose: Delete notification
   * Logic:
   * - Prevents parent click event
   * - Emits delete event
   */
  deleteItem(event: Event) {
    event.stopPropagation();
    this.deleteNotification.emit(this.notification.id);
  }

  /**
   * Purpose: Handle notification click (redirect)
   * Logic:
   * - Prevents unwanted bubbling
   * - Emits redirect event if URL exists
   */
  handleRedirect(event: Event) {
    event.stopPropagation();
    if (this.notification.redirectUrl) {
      // Auto-mark as read on redirect
      if (!this.notification.read) {
        this.read.emit(this.notification.id);
      }
      this.redirect.emit(this.notification.redirectUrl);
    }
  }
}