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
//for redirection to dummy dashboards
import { NOTIFICATION_REDIRECT_MAP } from '../../config/notification-redirect.config';
import { Notification } from '../../models/notification.model';

@Component({
  selector: 'app-notification-badge',
  standalone: true,
  imports: [CommonModule, NotificationList],
  templateUrl: './notification-badge.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotificationBadge {

  private notificationService = inject(NotificationService);
  private router = inject(Router);

  // Dropdown open/close state
  //isOpen = signal(false);
  isHovering = signal(false);


  private closeTimeout: any = null;
  //to not flicker dropdown when moving mouse between badge and dropdown
  openDropdown() {
    if (this.closeTimeout) {
      clearTimeout(this.closeTimeout);
    }
    this.isHovering.set(true);
  }

  closeDropdown() {
    this.closeTimeout = setTimeout(() => {
      this.isHovering.set(false);
    }, 150); // small delay prevents flicker
  }
  //for redirection based on notification type
  redirect(notification: Notification) {
    const config = NOTIFICATION_REDIRECT_MAP[notification.type];

    if (config) {
      this.router.navigateByUrl(config.path);
    }
  }
  // All notifications (already filtered by role in service)
  notifications = this.notificationService.notifications;

  loading = this.notificationService.loading;

  // 🔴 Instead of unreadCount → we use hasUnread
  hasUnread = computed(() =>
    this.notifications().some(n => !n.read)
  );

  // Show latest 5 notifications in dropdown
  topFiveNotifications = computed(() =>
    [...this.notifications()]
      .sort((a, b) =>
        new Date(b.createdAt).getTime() -
        new Date(a.createdAt).getTime()
      )
      .slice(0, 5)
  );

  // toggleDropdown() {
  //   this.isOpen.update(v => !v);
  // }

  // closeDropdown() {
  //   this.isOpen.set(false);
  // }

  goToDashboard() {
    this.router.navigate(['/student/notifications']);
  }

  markAsRead(id: string) {
    this.notificationService.markAsRead(id);
  }

  deleteNotification(id: string) {
    this.notificationService.deleteNotification(id);
  }

}