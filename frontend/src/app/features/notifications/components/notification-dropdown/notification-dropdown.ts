import { Component, inject, computed, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { NotificationService } from '../../services/notification.service';
import { NotificationList } from '../notification-list/notification-list';

@Component({
  selector: 'app-notification-dropdown',
  standalone: true,
  imports: [CommonModule, NotificationList],
  templateUrl: './notification-dropdown.html',
})
export class NotificationDropdownComponent {
  private router = inject(Router);
  public notificationService = inject(NotificationService);

  @Output() close = new EventEmitter<void>();

  // --- Notification Data ---
  notifications = this.notificationService.notifications;
  loading = this.notificationService.loading;

  topFiveNotifications = computed(() =>
    [...this.notifications()]
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, 5)
  );

  // --- Actions ---
  markAsRead(id: string) {
    this.notificationService.markAsRead(id);
  }

  markAllAsRead() {
    this.notificationService.markAllAsRead();
  }

  deleteNotification(id: string) {
    this.notificationService.deleteNotification(id);
  }

  goToDashboard() {
    this.router.navigate(['/student/notifications']);
    this.close.emit();
  }
}
