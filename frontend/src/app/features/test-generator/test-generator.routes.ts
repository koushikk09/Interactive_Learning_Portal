// test-generator.routes.ts

import { Routes } from '@angular/router';
import { TestGeneratorPageComponent } from './dashboard/pages/test-generator-page.component/test-generator-page.component';
import { ExamPageComponent } from './shared/components/exam-page.component/exam-page.component';
import { ScheduledTestsInstructions } from './scheduled-tests/components/scheduled-tests-instructions copy/scheduled-tests-instructions';
import { CustomTestsAttempt } from './custom-tests/pages/custom-tests-attempt/custom-tests-attempt/custom-tests-attempt';

export const STUDENT_TEST_GENERATOR_ROUTES: Routes = [
  {
    path: '',
    component: TestGeneratorPageComponent
  },
  { 
    path: 'exam/scheduled-tests/instructions/:examType',
    component: ScheduledTestsInstructions
  },
  {
    path: 'exam/:examType',
    component: ExamPageComponent
  },
  {
    path: 'exam/custom-test/:subject/:topic/:difficulty/:questions/:timer',
    component: CustomTestsAttempt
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