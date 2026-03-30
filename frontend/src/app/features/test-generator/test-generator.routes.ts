import { Routes } from '@angular/router';
import { TestGeneratorPageComponent } from './dashboard/pages/test-generator-page.component/test-generator-page.component';

export const STUDENT_TEST_GENERATOR_ROUTES: Routes = [
  {
    path: '',
    component: TestGeneratorPageComponent
  }
];

export const INSTRUCTOR_TEST_GENERATOR_ROUTES: Routes = [
  {
    path: 'question-management',
    data: { breadcrumb: 'Question Bank' },
    loadChildren: () =>
      import('./question-management/question-management.routes')
        .then(m => m.QUESTION_MANAGEMENT_ROUTES)
  },
  {
    path: 'teacher-dashboard',
    data: { breadcrumb: 'Dashboard' },
    loadChildren: () =>
      import('./teacher-test-dashboard/teacher-test-dashboard.routes')
        .then(m => m.TEACHER_TEST_DASHBOARD_ROUTES)
  }
];

export const ADMIN_TEST_GENERATOR_ROUTES: Routes = [
  {
    path: '',
    redirectTo: 'scheduled-tests',
    pathMatch: 'full',
  },
  {
    path: 'scheduled-tests',
    data: { breadcrumb: 'SME Tests' },
    loadChildren: () =>
      import('./scheduled-tests/scheduled-tests.routes')
        .then(m => m.SME_SCHEDULED_TESTS_ROUTES),
  },
];
