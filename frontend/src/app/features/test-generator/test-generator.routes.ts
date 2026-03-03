
import { Routes } from '@angular/router';
import { TestGeneratorPageComponent } from './dashboard/pages/test-generator-page.component/test-generator-page.component';
import { ExamPageComponent } from './shared/components/exam-page.component/exam-page.component';
import { ScheduledTestsInstructions } from './scheduled-tests/components/scheduled-tests-instructions copy/scheduled-tests-instructions';
import { CustomTestsAttempt } from './custom-tests/pages/custom-tests-attempt/custom-tests-attempt/custom-tests-attempt';
import { BulkUploadComponent } from './question-management/pages/upload-bulk-questions.component/upload-bulk-questions.component';

export const TEST_GENERATOR_ROUTES: Routes = [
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
  },
  {
    path: 'create-question',
    loadComponent: () => import('./question-management/pages/question-creation/create-question.component/create-question.component').then(m => m.CreateQuestionComponent)
  },
  {
    path:'uploadbulk',
    component: BulkUploadComponent
  },
];

