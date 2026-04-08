import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  Output
} from '@angular/core';
import { CommonModule } from '@angular/common';
import type { Notification } from '../../models/notification.model';
import { NotificationItem } from '../notification-item/notification-item';

@Component({
  selector: 'app-notification-list',
  standalone: true,
  imports: [CommonModule, NotificationItem],
  templateUrl: './notification-list.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotificationList {

  // 🔥 Accept notifications from parent (badge)
  @Input({ required: true }) notifications: Notification[] = [];

  @Input() loading = false;

  @Output() read = new EventEmitter<string>();
  @Output() deleteNotification = new EventEmitter<string>();
  @Output() redirect = new EventEmitter<string>();

  trackById(index: number, item: Notification) {
    return item.id;
  }

  markAsRead(id: string) {
    this.read.emit(id);
  }

  delete(id: string) {
    this.deleteNotification.emit(id);
  }

  handleRedirect(url: string) {
    this.redirect.emit(url);
  }
}