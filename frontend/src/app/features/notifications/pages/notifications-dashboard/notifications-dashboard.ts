import {
  ChangeDetectionStrategy,
  Component,
  inject,
  signal,
  computed
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { NotificationService } from '../../services/notification.service';
import { NotificationList } from '../../components/notification-list/notification-list';

@Component({
  selector: 'app-notifications-dashboard',
  standalone: true,
  imports: [CommonModule, NotificationList],
  templateUrl: './notifications-dashboard.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotificationsDashboard {

  private notificationService = inject(NotificationService);

  notifications = this.notificationService.notifications;
  loading = this.notificationService.loading;

  // 🔥 Filter state
  filter = signal<'ALL' | 'UNREAD'>('ALL');

  filteredNotifications = computed(() => {
    const list = this.notifications();

    if (this.filter() === 'UNREAD') {
      return list.filter(n => !n.read);
    }

    return list;
  });

  setFilter(value: 'ALL' | 'UNREAD') {
    this.filter.set(value);
  }

  markAsRead(id: string) {
    this.notificationService.markAsRead(id);
  }

  delete(id: string) {
    this.notificationService.deleteNotification(id);
  }
}