import { Routes } from '@angular/router';

export const DOUBT_ROUTES: Routes = [

  // ── Student ─────────────────────────────
  {
    path: 'student/:studentId',
    loadComponent: () =>
      import('./student/pages/subject-doubts/subject-doubts')
        .then((m) => m.SubjectDoubtsComponent),
  },

  // ── Teacher doubts page ─────────────────
  {
    path: 'teacher/:teacherId/doubts',
    loadComponent: () =>
      import('./teacher/pages/teacher-subject-doubts/teacher-subject-doubts')
        .then((m) => m.TeacherSubjectDoubtsComponent),
  },

  // ── Teacher home ────────────────────────
  {
    path: 'teacher/:teacherId',
    loadComponent: () =>
      import('./teacher/pages/teacher-doubt-home/teacher-doubt-home')
        .then((m) => m.TeacherDoubtHomeComponent),
  },

  // ── Default inside doubts ───────────────
  {
    path: '',
    redirectTo: 'student/1',
    pathMatch: 'full',
  },

  {
    path: '**',
    redirectTo: 'student/1',
  },
];