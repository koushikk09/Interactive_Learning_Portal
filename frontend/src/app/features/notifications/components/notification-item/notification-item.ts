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
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotificationItem {

  @Input({ required: true }) notification!: Notification;

  @Output() read = new EventEmitter<string>();
  @Output() deleteNotification = new EventEmitter<string>();
  @Output() redirect = new EventEmitter<string>();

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

  getTimeAgo(date: string) {
    const now = new Date().getTime();
    const past = new Date(date).getTime();
    const diff = Math.floor((now - past) / 1000);

    if (diff < 60) return `${diff}s ago`;
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return `${Math.floor(diff / 86400)}d ago`;
  }

  markAsRead(event: Event) {
    event.stopPropagation();
    if (!this.notification.read) {
      this.read.emit(this.notification.id);
    }
  }

  deleteItem(event: Event) {
    event.stopPropagation();
    this.deleteNotification.emit(this.notification.id);
  }

  handleRedirect(event: Event) {
    event.stopPropagation();
    if (this.notification.redirectUrl) {
      this.redirect.emit(this.notification.redirectUrl);
    }
  }
}