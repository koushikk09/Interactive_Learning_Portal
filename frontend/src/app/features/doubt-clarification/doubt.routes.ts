// src/app/features/doubt-clarification/doubt.routes.ts

import { Routes } from '@angular/router';
import { authGuard } from '../../core/guards/auth.guards';
import { roleGuard } from '../../core/guards/role.guard';

export const DOUBT_ROUTES: Routes = [

  // ── Student ────────────────────────────────────────────────────────────────
  // Route: /doubts/student
  // No studentId in URL — identity resolved from JWT token via interceptor
  {
    path: 'student',
    canActivate: [authGuard, roleGuard],
    data: { role: 'STUDENT' },
    loadComponent: () =>
      import('./student/pages/subject-doubts/subject-doubts')
        .then((m) => m.SubjectDoubtsComponent),
  },

  // ── Teacher ────────────────────────────────────────────────────────────────
  // Route: /doubts/teacher
  // No teacherId in URL — identity resolved from JWT token via interceptor
  {
    path: 'teacher',
    canActivate: [authGuard, roleGuard],
    data: { role: 'TEACHER' },
    loadComponent: () =>
      import('./teacher/pages/teacher-subject-doubts/teacher-subject-doubts')
        .then((m) => m.TeacherSubjectDoubtsComponent),
  },

  // ── Default redirects ──────────────────────────────────────────────────────
  {
    path: '',
    redirectTo: 'student',
    pathMatch: 'full',
  },

  {
    path: '**',
    redirectTo: 'student',
  },

];