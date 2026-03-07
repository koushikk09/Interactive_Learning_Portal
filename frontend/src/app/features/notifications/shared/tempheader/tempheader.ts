import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NotificationBadge } from '../../components/notification-badge/notification-badge';
@Component({
  selector: 'app-temp-header',
  standalone: true,
  imports: [CommonModule, NotificationBadge],
  templateUrl: './tempheader.html'
})
export class TempHeader {}