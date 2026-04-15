import { Routes } from '@angular/router';

export const SME_SCHEDULED_TESTS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/admin/sme-tests-list/sme-tests-list').then(m => m.SmeTestsListPage),
    data: { breadcrumb: 'SME Tests' },
  },
  {
    path: 'create',
    loadComponent: () => import('./pages/admin/sme-tests-list/sme-tests-list').then(m => m.SmeTestsListPage),
    data: { breadcrumb: 'Create SME Test' },
  },
  {
    path: ':testId/builder',
    loadComponent: () => import('./pages/admin/sme-tests-list/sme-tests-list').then(m => m.SmeTestsListPage),
    data: { breadcrumb: 'Builder' },
  },
  {
    path: ':testId/question-bank',
    loadComponent: () => import('./pages/admin/sme-tests-list/sme-tests-list').then(m => m.SmeTestsListPage),
    data: { breadcrumb: 'Question Bank' },
  },
  {
    path: ':testId/schedule',
    loadComponent: () => import('./pages/admin/sme-tests-list/sme-tests-list').then(m => m.SmeTestsListPage),
    data: { breadcrumb: 'Schedule' },
  },
  {
    path: ':testId/preview',
    loadComponent: () => import('./pages/admin/sme-tests-list/sme-tests-list').then(m => m.SmeTestsListPage),
    data: { breadcrumb: 'Preview' },
  },
];

export const INSTRUCTOR_SCHEDULED_TESTS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/instructor/instructor-tests-list/instructor-tests-list').then(m => m.InstructorTestsListPage),
    data: { breadcrumb: 'Scheduled Tests' },
  },
  {
    path: 'create',
    loadComponent: () =>
      import('./pages/instructor/create-instructor-test/create-instructor-test').then(m => m.CreateInstructorTestPage),
    data: { breadcrumb: 'Create Test' },
  },
  {
    path: ':testId/edit',
    loadComponent: () =>
      import('./pages/instructor/create-instructor-test/create-instructor-test').then(m => m.CreateInstructorTestPage),
    data: { breadcrumb: 'Edit Test' },
  },
];
