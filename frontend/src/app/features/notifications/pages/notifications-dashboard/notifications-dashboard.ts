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
//import { NotificationBadge } from '../../components/notification-badge/notification-badge';
import { TempHeader } from '../../shared/tempheader/tempheader';
@Component({
  selector: 'app-notifications-dashboard',
  standalone: true,
  imports: [CommonModule, TempHeader],
  templateUrl: './notifications-dashboard.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotificationsDashboard {

  private notificationService = inject(NotificationService);
  private router = inject(Router);
  //mock auth to switch roles and see different notifications
  private authService = inject(MockAuthService);

  //to switch role and see different notifications
    switchRole(role: any) {
  this.authService.setRole(role);
}

  activeTab = signal<'all' | 'unread'>('all');

  notifications = this.notificationService.notifications;

  unreadCount = computed(() =>
    this.notifications().filter(n => !n.read).length
  );

  filteredNotifications = computed(() => {
    if (this.activeTab() === 'all') {
      return this.notifications();
    }
    return this.notifications().filter(n => !n.read);
  });

  setTab(tab: 'all' | 'unread') {
    this.activeTab.set(tab);
  }

  markAsRead(id: string, event?: Event) {
    event?.stopPropagation();
    this.notificationService.markAsRead(id);
  }

  deleteNotification(id: string, event?: Event) {
    event?.stopPropagation();
    this.notificationService.deleteNotification(id);
  }

  markAllAsRead() {
    this.notifications().forEach(n => {
      if (!n.read) {
        this.notificationService.markAsRead(n.id);
      }
    });
  }

  navigate(notification: any) {
    if (notification.redirectUrl) {
      this.router.navigateByUrl(notification.redirectUrl);
    }
  }

  getTimeAgo(date: string) {
    const now = new Date().getTime();
    const past = new Date(date).getTime();
    const diff = Math.floor((now - past) / 1000);

    if (diff < 60) return `${diff}s ago`;
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return `${Math.floor(diff / 86400)}d ago`;
  }

  getIcon(type: NotificationType): string {
    switch (type) {
      case 'LIVE_CLASS_SCHEDULED':
      case 'MISSED_LIVE_CLASS':
        return 'video';

      case 'PAYMENT_SUCCESSFUL':
      case 'FEE_PAYMENT_RECEIVED':
        return 'credit-card';

      case 'EXAM_SCHEDULED':
      case 'TEST_RESULTS_PUBLISHED':
      case 'EXAM_RESULTS_PUBLISHED':
        return 'clipboard';

      case 'STUDENT_RAISED_DOUBT':
      case 'TEACHER_REPLIED_TO_DOUBT':
        return 'chat';

      default:
        return 'bell';
    }
  }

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
        return 'bg-blue-50 text-blue-600';

      case 'STUDENT_RAISED_DOUBT':
      case 'TEACHER_REPLIED_TO_DOUBT':
        return 'bg-yellow-50 text-yellow-600';

      default:
        return 'bg-gray-100 text-blue-600';
    }
  }
}