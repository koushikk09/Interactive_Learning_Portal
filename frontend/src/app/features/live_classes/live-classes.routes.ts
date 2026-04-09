import { Routes } from '@angular/router';
import { liveClassesGuard } from './live-classes.guard';

export const STUDENT_LIVE_CLASSES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/student-dashboard/student-dashboard.component')
        .then(m => m.StudentDashboardComponent),
  },
  {
    path: 'live-room/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['student'] },
    loadComponent: () =>
      import('./components/live-room/live-room.component')
        .then(m => m.LiveRoomComponent),
  },
];

export const TEACHER_LIVE_CLASSES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/teacher-dashboard/teacher-dashboard.component')
        .then(m => m.TeacherDashboardComponent),
  },
  {
    path: 'schedule',
    loadComponent: () =>
      import('./components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent),
  },
  {
    path: 'schedule/:id',
    loadComponent: () =>
      import('./components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent),
  },
  {
    path: 'live-room/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./components/live-room/live-room.component')
        .then(m => m.LiveRoomComponent),
  },
];

export const LIVE_CLASSES_ROUTES: Routes = [
  {
    path: 'student/live-sessions/live-room/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['student'] },
    loadComponent: () =>
      import('./components/live-room/live-room.component')
        .then(m => m.LiveRoomComponent),
  },
  {
    path: 'instructor/live-sessions/live-room/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./components/live-room/live-room.component')
        .then(m => m.LiveRoomComponent),
  },
];
