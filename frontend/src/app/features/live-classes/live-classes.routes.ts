// Purpose: Defines route mappings for live classes teacher/student dashboards and room pages.
// Author: shivani
import { Routes } from '@angular/router';

export const LIVE_CLASSES_ROUTES: Routes = [
  {
    path: 'instructor/live-sessions',
    loadComponent: () =>
      import('./pages/teacher/teacher-live-sessions-page.component').then(
        (m) => m.TeacherLiveSessionsPageComponent
      )
  },
  {
    path: 'instructor/live-sessions/:id/room',
    data: { role: 'teacher' },
    loadComponent: () =>
      import('./pages/room/live-room-page.component').then((m) => m.LiveRoomPageComponent)
  },
  {
    path: 'teacher/live-sessions',
    redirectTo: 'instructor/live-sessions',
    pathMatch: 'full'
  },
  {
    path: 'teacher/live-sessions/:id/room',
    redirectTo: 'instructor/live-sessions/:id/room',
    pathMatch: 'full'
  },
  {
    path: 'student/live-classes',
    loadComponent: () =>
      import('./pages/student/student-live-classes-page.component').then(
        (m) => m.StudentLiveClassesPageComponent
      )
  },
  {
    path: 'student/live-sessions/:id/room',
    data: { role: 'student' },
    loadComponent: () =>
      import('./pages/room/live-room-page.component').then((m) => m.LiveRoomPageComponent)
  },
  {
    path: 'instructor/dashboard',
    redirectTo: 'instructor/live-sessions',
    pathMatch: 'full'
  },
  {
    path: 'teacher/dashboard',
    redirectTo: 'instructor/live-sessions',
    pathMatch: 'full'
  },
  {
    path: 'student/dashboard',
    redirectTo: 'student/live-classes',
    pathMatch: 'full'
  }
];
