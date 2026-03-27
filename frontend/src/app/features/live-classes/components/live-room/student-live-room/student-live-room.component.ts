import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { LiveRoomFloatingPollComponent } from '../live-room-floating-poll/live-room-floating-poll.component';
import { LiveRoomFooterComponent } from '../live-room-footer/live-room-footer.component';
import { LiveRoomSidePanelComponent } from '../live-room-side-panel/live-room-side-panel.component';
import { LiveRoomBase } from '../live-room.component';

@Component({
  selector: 'app-student-live-room',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    LucideAngularModule,
    LiveRoomSidePanelComponent,
    LiveRoomFooterComponent,
    LiveRoomFloatingPollComponent,
  ],
  templateUrl: './student-live-room.component.html',
  styleUrls: ['./student-live-room.component.css'],
})
export class StudentLiveRoomComponent extends LiveRoomBase {
  protected readonly pageRole = 'student' as const;
}
