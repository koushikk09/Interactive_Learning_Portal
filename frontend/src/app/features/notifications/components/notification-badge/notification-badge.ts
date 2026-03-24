/**
 * Author: Srujana
 *
 * Purpose: Notification Badge Component (Business Logic)
 * Description:
 * - Manages notification state using Angular Signals
 * - Controls hover-based dropdown behavior
 * - Provides derived data (unread status, top 5 notifications)
 * - Handles navigation and notification actions (read, delete, redirect)
 */

import {
  ChangeDetectionStrategy,
  Component,
  computed,
  inject,
  signal
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { NotificationService } from '../../services/notification.service';
import { NotificationList } from '../notification-list/notification-list';
import { NOTIFICATION_REDIRECT_MAP } from '../../config/notification-redirect.config';
import { Notification } from '../../models/notification.model';

@Component({
  selector: 'app-notification-badge',
  standalone: true,
  imports: [CommonModule, NotificationList],
  templateUrl: './notification-badge.html',
  changeDetection: ChangeDetectionStrategy.OnPush // Purpose: Improves performance using optimized change detection
})
export class NotificationBadge {

  // Purpose: Inject service to manage notification data
  private notificationService = inject(NotificationService);

  // Purpose: Inject router for navigation between pages
  private router = inject(Router);

  // Purpose: Tracks whether dropdown is visible (hover state)
  isHovering = signal(false);

  // Purpose: Stores timeout reference to prevent UI flickering
  private closeTimeout: any = null;

  /**
   * Purpose: Opens dropdown when mouse enters component
   * Logic:
   * - Cancels any pending close timeout
   * - Sets hover state to true
   */
  openDropdown() {
    if (this.closeTimeout) {
      clearTimeout(this.closeTimeout);
    }
    this.isHovering.set(true);
  }

  /**
   * Purpose: Closes dropdown with slight delay
   * Logic:
   * - Adds delay to avoid flickering when cursor moves between elements
   */
  closeDropdown() {
    this.closeTimeout = setTimeout(() => {
      this.isHovering.set(false);
    }, 150);
  }

  /**
   * Purpose: Redirect user based on notification type
   * Logic:
   * - Uses predefined redirect configuration map
   */
  redirect(notification: Notification) {
    const config = NOTIFICATION_REDIRECT_MAP[notification.type];

    if (config) {
      this.router.navigateByUrl(config.path);
    }
  }

  /**
   * Purpose: Reactive list of notifications from service
   */
  notifications = this.notificationService.notifications;

  /**
   * Purpose: Loading state of notifications
   */
  loading = this.notificationService.loading;

  /**
   * Purpose: Check if there are unread notifications
   * Type: Computed Signal
   * Logic:
   * - Returns true if any notification is not marked as read
   */
  hasUnread = computed(() =>
    this.notifications().some(n => !n.read)
  );

  /**
   * Purpose: Get latest 5 notifications for dropdown preview
   * Type: Computed Signal
   * Logic:
   * - Sort notifications by most recent
   * - Return top 5 entries
   */
  topFiveNotifications = computed(() =>
    [...this.notifications()]
      .sort((a, b) =>
        new Date(b.createdAt).getTime() -
        new Date(a.createdAt).getTime()
      )
      .slice(0, 5)
  );

  /**
   * Purpose: Navigate to full notifications dashboard
   */
  goToDashboard() {
    this.router.navigate(['/student/notifications']);
  }

  /**
   * Purpose: Mark a notification as read
   */
  markAsRead(id: string) {
    this.notificationService.markAsRead(id);
  }

  /**
   * Purpose: Delete a notification
   */
  deleteNotification(id: string) {
    this.notificationService.deleteNotification(id);
  }

}