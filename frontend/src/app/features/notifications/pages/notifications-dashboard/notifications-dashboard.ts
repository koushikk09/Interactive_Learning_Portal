/**
 * Author: Srujana
 *
 * Purpose: Notifications Dashboard Component (Full Page Logic)
 * Description:
 * - Manages notification display and filtering (All / Unread)
 * - Handles user actions (mark as read, delete, mark all as read)
 * - Supports navigation based on notification data
 * - Uses Angular Signals for reactive state management
 */

import {
  ChangeDetectionStrategy,
  Component,
  computed,
  inject,
  signal
} from '@angular/core';
import { MockAuthService } from '../../services/mock-auth.service';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { UserRole } from '../../models/notification.model';
import { NotificationService } from '../../services/notification.service';
import { NotificationType } from '../../models/notification.model';

@Component({
  selector: 'app-notifications-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifications-dashboard.html',
  changeDetection: ChangeDetectionStrategy.OnPush // Purpose: Improves performance using OnPush strategy
})
export class NotificationsDashboard {

  // Purpose: Inject notification service for data operations
  private notificationService = inject(NotificationService);

  // Purpose: Inject router for navigation
  private router = inject(Router);

  // Purpose: Mock auth service to simulate role switching (for testing/demo)
  private authService = inject(MockAuthService);

  /**
   * Purpose: Switch user role (used for testing different notification views)
   */
  switchRole(role: UserRole) {
    this.authService.setRole(role);
  }

  /**
   * Purpose: Stores currently selected tab (All / Unread)
   * Type: Signal
   */
  activeTab = signal<'all' | 'unread'>('all');

  /**
   * Purpose: Reactive notifications list from service
   */
  notifications = this.notificationService.notifications;

  /**
   * Purpose: Count of unread notifications
   * Type: Computed Signal
   */
  unreadCount = computed(() =>
    this.notifications().filter(n => !n.read).length
  );

  /**
   * Purpose: Filter notifications based on selected tab
   * Logic:
   * - 'all' → return all notifications
   * - 'unread' → return only unread notifications
   */
  filteredNotifications = computed(() => {
    if (this.activeTab() === 'all') {
      return this.notifications();
    }
    return this.notifications().filter(n => !n.read);
  });

  /**
   * Purpose: Update active tab
   */
  setTab(tab: 'all' | 'unread') {
    this.activeTab.set(tab);
  }

  /**
   * Purpose: Mark a notification as read
   * Logic:
   * - Prevents parent click event (navigation)
   */
  markAsRead(id: string, event?: Event) {
    event?.stopPropagation();
    this.notificationService.markAsRead(id);
  }

  /**
   * Purpose: Delete a notification
   * Logic:
   * - Prevents parent click event
   */
  deleteNotification(id: string, event?: Event) {
    event?.stopPropagation();
    this.notificationService.deleteNotification(id);
  }

  /**
   * Purpose: Mark all notifications as read
   * Logic:
   * - Iterates through notifications and updates unread ones
   */
  markAllAsRead() {
    this.notifications().forEach(n => {
      if (!n.read) {
        this.notificationService.markAsRead(n.id);
      }
    });
  }

  /**
   * Purpose: Navigate based on notification redirect URL
   */
  navigate(notification: any) {
    if (notification.redirectUrl) {
      this.router.navigateByUrl(notification.redirectUrl);
    }
  }

  /**
   * Purpose: Convert timestamp into relative time (e.g., "5m ago")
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
   * Purpose: Get icon type based on notification type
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
   * Purpose: Get icon styling based on notification type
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
}