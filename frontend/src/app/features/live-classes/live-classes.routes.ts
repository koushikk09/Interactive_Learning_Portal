import { Routes } from '@angular/router';

export const LIVE_CLASSES_ROUTES: Routes = [
  {
    path: 'live',
    loadComponent: () =>
      import('./pages/role-select/role-select.component').then((m) => m.RoleSelectComponent),
  },
  {
    path: 'teacher',
    loadComponent: () =>
      import('./pages/teacher-dashboard/teacher-dashboard.component').then((m) => m.TeacherDashboardComponent),
  },
  {
    path: 'student',
    loadComponent: () =>
      import('./pages/student-dashboard/student-dashboard.component').then((m) => m.StudentDashboardComponent),
  },
  {
    path: 'teacher/schedule',
    loadComponent: () =>
      import('./components/schedule-live-class/schedule-live-class.component').then((m) => m.ScheduleLiveClassComponent),
  },
  {
    path: 'live/:id/teacher',
    loadComponent: () =>
      import('./components/live-room/live-room.component').then((m) => m.LiveRoomComponent),
  },
  {
    path: 'live/:id/student',
    loadComponent: () =>
      import('./components/live-room/live-room.component').then((m) => m.LiveRoomComponent),
  },
  {
    path: 'teacher/quiz/:classId',
    loadComponent: () =>
      import('./components/quiz/teacher-quiz/teacher-quiz.component').then((m) => m.TeacherQuizComponent),
  },
  {
    path: 'student/quiz/:classId',
    loadComponent: () =>
      import('./components/quiz/student-quiz/student-quiz.component').then((m) => m.StudentQuizComponent),
  },
];
