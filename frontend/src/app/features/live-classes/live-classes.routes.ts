/**
 * Author: Renikunta Shivani
 * Description: Defines the route configuration used by the live classes feature in the frontend.
 */
import { Routes } from '@angular/router';
import { liveClassesRedirectGuard, liveClassesSessionGuard } from './live-classes.guard';

export const LIVE_CLASSES_ROUTES: Routes = [
  // Redirect the base live route to the correct dashboard based on the logged-in role.
  {
    path: '',
    pathMatch: 'full',
    canActivate: [liveClassesRedirectGuard],
  },
  // Teacher analytics page for reviewing completed live class details.
  {
    path: 'teacher/view-details/:id',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'teacher' },
    loadComponent: () =>
      import('./pages/teacher-view-details/teacher-view-details.component').then((m) => m.TeacherViewDetailsComponent),
  },
  // Teacher dashboard entry point used by the instructor live sessions feature.
  {
    path: 'teacher',
    pathMatch: 'full',
    redirectTo: '/instructor/live-sessions',
  },
  // Student dashboard entry point used by the student live sessions feature.
  {
    path: 'student',
    pathMatch: 'full',
    redirectTo: '/student/live-sessions',
  },
  // Teacher live room route for broadcasting and controlling the session.
  {
    path: ':id/teacher',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'teacher' },
    loadComponent: () =>
      import('./components/live-room/live-room.component').then((m) => m.LiveRoomComponent),
  },
  // Student live room route for joining the active class session.
  {
    path: ':id/student',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'student' },
    loadComponent: () =>
      import('./components/live-room/live-room.component').then((m) => m.LiveRoomComponent),
  },
  // Teacher quiz route shown after a live class ends.
  {
    path: 'teacher/quiz/:classId',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'teacher' },
    loadComponent: () =>
      import('./components/quiz/teacher-quiz/teacher-quiz.component').then((m) => m.TeacherQuizComponent),
  },
  // Student quiz route used for attempting the class quiz.
  {
    path: 'student/quiz/:classId',
    canActivate: [liveClassesSessionGuard],
    data: { expectedRole: 'student' },
    loadComponent: () =>
      import('./components/quiz/student-quiz/student-quiz.component').then((m) => m.StudentQuizComponent),
  },
];
