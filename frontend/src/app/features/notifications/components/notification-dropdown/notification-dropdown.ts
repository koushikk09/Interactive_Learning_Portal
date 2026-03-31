/**
 * Author: Srujana
 *
 * Purpose: Notification Dropdown Component
 * Description:
 * - Displays a dropdown list of notifications
 * - Shows latest 5 notifications
 * - Provides actions like mark as read, delete, mark all as read
 * - Handles navigation to full notifications dashboard
 * - Emits close event to parent component
 */

import { Component, inject, computed, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { NotificationService } from '../../services/notification.service';
import { MockAuthService } from '../../services/mock-auth.service';
import { NotificationList } from '../notification-list/notification-list';

@Component({
  selector: 'app-notification-dropdown',
  standalone: true,
  imports: [CommonModule, NotificationList],
  templateUrl: './notification-dropdown.html',
})
export class NotificationDropdownComponent {

  // Purpose: Inject router for navigation
  private router = inject(Router);

  // Purpose: Inject notification service to access data and actions
  public notificationService = inject(NotificationService);

  // Purpose: Inject mock auth service to access user role
  private authService = inject(MockAuthService);

  /**
   * Purpose: Emit event to parent component to close dropdown
   */
  @Output() close = new EventEmitter<void>();

  // -------------------- Notification Data --------------------

  /**
   * Purpose: Reactive notifications list from service
   */
  notifications = this.notificationService.notifications;

  /**
   * Purpose: Loading state of notifications
   */
  loading = this.notificationService.loading;

  /**
   * Purpose: Get latest 5 notifications
   * Type: Computed Signal
   * Logic:
   * - Sort notifications by most recent
   * - Return top 5 items
   */
  topFiveNotifications = computed(() =>
    [...this.notifications()]
      .sort((a, b) =>
        new Date(b.createdAt).getTime() -
        new Date(a.createdAt).getTime()
      )
      .slice(0, 5)
  );

  // -------------------- Actions --------------------

  /**
   * Purpose: Mark a single notification as read
   */
  markAsRead(id: string) {
    this.notificationService.markAsRead(id);
  }

  /**
   * Purpose: Mark all notifications as read
   */
  markAllAsRead() {
    this.notificationService.markAllAsRead();
  }

  /**
   * Purpose: Delete a notification
   */
  deleteNotification(id: string) {
    this.notificationService.deleteNotification(id);
  }

  /**
   * Purpose: Navigate to full notifications dashboard
   * Additional:
   * - Emits close event to hide dropdown
   */
  goToDashboard() {
    const rolePrefix = this.authService.role().toLowerCase();
    this.router.navigate([`/${rolePrefix}/notifications`]);
    this.close.emit();
  }
}