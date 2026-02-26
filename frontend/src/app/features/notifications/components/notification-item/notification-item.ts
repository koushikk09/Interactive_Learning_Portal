import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  Output
} from '@angular/core';
import { CommonModule } from '@angular/common';
import type { Notification } from '../../models/notification.model';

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

  // renamed from delete → deleteNotification (safer)
  @Output() deleteNotification = new EventEmitter<string>();

  markAsRead() {
    if (!this.notification.read) {
      this.read.emit(this.notification.id);
    }
  }

  deleteItem(event: Event) {
    event.stopPropagation();
    this.deleteNotification.emit(this.notification.id);
  }
}