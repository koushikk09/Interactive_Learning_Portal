/**
 * Author: Renikunta Shivani
 * Description: Defines the route configuration used by the live classes feature in the frontend.
 */
import { Routes } from '@angular/router';
import { liveClassesRedirectGuard } from './live-classes.guard';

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
    pathMatch: 'full',
    redirectTo: '/instructor/live-sessions/view-details/:id',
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
    path: 'teacher/live-room/:id',
    pathMatch: 'full',
    redirectTo: '/instructor/live-sessions/live-room/:id',
  },
  // Student live room route for joining the active class session.
  {
    path: 'student/live-room/:id',
    pathMatch: 'full',
    redirectTo: '/student/live-sessions/live-room/:id',
  },
  // Legacy teacher live room route kept as a redirect so older links still work.
  {
    path: ':id/teacher',
    pathMatch: 'full',
    redirectTo: '/instructor/live-sessions/live-room/:id',
  },
  // Legacy student live room route kept as a redirect so older links still work.
  {
    path: ':id/student',
    pathMatch: 'full',
    redirectTo: '/student/live-sessions/live-room/:id',
  },
  // Teacher quiz route shown after a live class ends.
  {
    path: 'teacher/quiz/:classId',
    pathMatch: 'full',
    redirectTo: '/instructor/live-sessions/quiz/:classId',
  },
  // Student quiz route used for attempting the class quiz.
  {
    path: 'student/quiz/:classId',
    pathMatch: 'full',
    redirectTo: '/student/live-sessions/quiz/:classId',
  },
];
