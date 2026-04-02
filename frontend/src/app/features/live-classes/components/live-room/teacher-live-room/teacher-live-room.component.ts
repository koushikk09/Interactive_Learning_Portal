import { Component } from '@angular/core';
import { LiveRoomComponent } from '../live-room.component';

@Component({
  selector: 'app-teacher-live-room',
  standalone: true,
  imports: [LiveRoomComponent],
  template: '<app-live-room></app-live-room>',
})
export class TeacherLiveRoomComponent {}
