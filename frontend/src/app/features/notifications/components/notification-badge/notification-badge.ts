import {
  ChangeDetectionStrategy,
  Component,
  computed,
  inject,
  signal,
  HostListener,
  OnInit
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { NotificationService } from '../../services/notification.service';
//import { NotificationItem } from '../notification-item/notification-item';
import { NotificationList } from '../notification-list/notification-list';

@Component({
  selector: 'app-notification-badge',
  standalone: true,
  imports: [CommonModule,  NotificationList],
  templateUrl: './notification-badge.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotificationBadge implements OnInit {

  private notificationService = inject(NotificationService);

  unreadCount = this.notificationService.unreadCount;
  notifications = this.notificationService.notifications;
  loading = this.notificationService.loading;

  displayCount = computed(() => {
    const count = this.unreadCount();
    return count > 99 ? '99+' : count;
  });

  isOpen = signal(false);

  ngOnInit(): void {
    //this.notificationService.getNotifications();
    //this.notificationService.startPolling(30000);
  }

  toggleDropdown() {
    this.isOpen.update(value => !value);
  }

  closeDropdown() {
    this.isOpen.set(false);
  }

  markAsRead(id: string) {
    this.notificationService.markAsRead(id);
  }

  markAll() {
    this.notificationService.markAllAsRead();
  }

  delete(id: string) {
    this.notificationService.deleteNotification(id);
  }

  trackById(index: number, item: any) {
    return item.id;
  }

  @HostListener('document:click', ['$event'])
  onClickOutside(event: Event) {
    if (!(event.target as HTMLElement).closest('.relative')) {
      this.closeDropdown();
    }
  }
}