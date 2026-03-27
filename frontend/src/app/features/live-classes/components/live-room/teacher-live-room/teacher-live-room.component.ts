import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { LiveRoomFooterComponent } from '../live-room-footer/live-room-footer.component';
import { LiveRoomSidePanelComponent } from '../live-room-side-panel/live-room-side-panel.component';
import { LiveRoomBase } from '../live-room.component';
import { TeacherLiveRoomControlsComponent } from '../teacher-live-room-controls/teacher-live-room-controls.component';

@Component({
  selector: 'app-teacher-live-room',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    LucideAngularModule,
    LiveRoomSidePanelComponent,
    LiveRoomFooterComponent,
    TeacherLiveRoomControlsComponent,
  ],
  templateUrl: './teacher-live-room.component.html',
  styleUrls: ['./teacher-live-room.component.css'],
})
export class TeacherLiveRoomComponent extends LiveRoomBase {
  protected readonly pageRole = 'teacher' as const;
}
