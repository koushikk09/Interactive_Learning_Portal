import { Routes } from '@angular/router';
import { liveClassesRedirectGuard, liveClassesSessionGuard } from './live-classes.guard';

export const LIVE_CLASSES_ROUTES: Routes = [
  {
    path: '',
    pathMatch: 'full',
    canActivate: [liveClassesRedirectGuard],
  },
  {
    path: 'teacher/view-details/:id',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'teacher' },
    loadComponent: () =>
      import('./pages/teacher-view-details/teacher-view-details.component').then((m) => m.TeacherViewDetailsComponent),
  },
  {
    path: 'teacher',
    pathMatch: 'full',
    redirectTo: '/instructor/live-sessions',
  },
  {
    path: 'student',
    pathMatch: 'full',
    redirectTo: '/student/live-sessions',
  },
  {
    path: ':id/teacher',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'teacher' },
    loadComponent: () =>
      import('./components/live-room/live-room.component').then((m) => m.LiveRoomComponent),
  },
  {
    path: ':id/student',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'student' },
    loadComponent: () =>
      import('./components/live-room/live-room.component').then((m) => m.LiveRoomComponent),
  },
  {
    path: 'teacher/quiz/:classId',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'teacher' },
    loadComponent: () =>
      import('./components/quiz/teacher-quiz/teacher-quiz.component').then((m) => m.TeacherQuizComponent),
  },
  {
    path: 'student/quiz/:classId',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'student' },
    loadComponent: () =>
      import('./components/quiz/student-quiz/student-quiz.component').then((m) => m.StudentQuizComponent),
  },
];
