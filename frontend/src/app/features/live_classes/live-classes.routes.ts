import { Routes } from '@angular/router';
import { liveClassesGuard } from './live-classes.guard';

// ── Student routes (nested under /student/live-sessions or /student/live-classes) ──
export const STUDENT_LIVE_CLASSES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/student-dashboard/student-dashboard.component')
        .then(m => m.StudentDashboardComponent),
  },
];

// ── Teacher routes (nested under /instructor/live-sessions or /instructor/live-classes) ──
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
];

// ── Standalone live room routes (top-level, full-screen, no layout wrapper) ──
// These are loaded via the /live/:id/:role route in app.routes.ts
// No separate LIVE_CLASSES_ROUTES needed — app.routes.ts handles /live/:id/:role directly.
export const LIVE_CLASSES_ROUTES: Routes = [];