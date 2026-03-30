import { Routes } from '@angular/router';

export const SME_SCHEDULED_TESTS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/sme-tests-list/sme-tests-list').then(m => m.SmeTestsListPage),
    data: { breadcrumb: 'SME Tests' },
  },
  {
    path: 'create',
    loadComponent: () =>
      import('./pages/create-sme-test/create-sme-test').then(m => m.CreateSmeTestPage),
    data: { breadcrumb: 'Create SME Test' },
  },
  {
    path: ':testId/builder',
    loadComponent: () =>
      import('./pages/test-builder/test-builder').then(m => m.TestBuilderPage),
    data: { breadcrumb: 'Builder' },
  },
  {
    path: ':testId/question-bank',
    loadComponent: () =>
      import('./pages/question-bank/question-bank').then(m => m.QuestionBankPage),
    data: { breadcrumb: 'Question Bank' },
  },
  {
    path: ':testId/schedule',
    loadComponent: () =>
      import('./pages/schedule-test/schedule-test').then(m => m.ScheduleTestPage),
    data: { breadcrumb: 'Schedule' },
  },
  {
    path: ':testId/preview',
    loadComponent: () =>
      import('./pages/test-preview/test-preview').then(m => m.TestPreviewPage),
    data: { breadcrumb: 'Preview' },
  },
];
