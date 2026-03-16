import { Routes } from '@angular/router';

export const LIVE_CLASSES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./components/role-select/role-select.component').then((m) => m.RoleSelectComponent),
  },
  {
    path: 'teacher',
    loadComponent: () =>
      import('./pages/teacher-dashboard/teacher-dashboard.component').then((m) => m.TeacherDashboardComponent),
  },
  {
    path: 'teacher/session/:id',
    loadComponent: () =>
      import('./pages/teacher-session-details/teacher-session-details.component').then((m) => m.TeacherSessionDetailsComponent),
  },
  {
    path: 'student',
    loadComponent: () =>
      import('./pages/student-dashboard/student-dashboard.component').then((m) => m.StudentDashboardComponent),
  },
  {
    path: ':id/teacher',
    loadComponent: () =>
      import('./components/live-room/live-room.component').then((m) => m.LiveRoomComponent),
  },
  {
    path: ':id/student',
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
