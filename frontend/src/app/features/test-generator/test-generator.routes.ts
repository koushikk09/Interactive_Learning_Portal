
import { Routes } from '@angular/router';
import { TestGeneratorPageComponent } from './dashboard/pages/test-generator-page.component/test-generator-page.component';
import { ExamPageComponent } from './shared/components/exam-page.component/exam-page.component';
import { ScheduledTestsInstructions } from './scheduled-tests/components/scheduled-tests-instructions copy/scheduled-tests-instructions';
import { CustomTestsAttempt } from './custom-tests/pages/custom-tests-attempt/custom-tests-attempt/custom-tests-attempt';
import { BulkUploadComponent } from './question-management/pages/upload-bulk-questions.component/upload-bulk-questions.component';
import { QuestionBankDashboard } from './question-management/pages/question-bank-dashboard/question-bank-dashboard';
import { CreateQuestionComponent } from './question-management/pages/question-creation/create-question.component/create-question.component';
import { AllQuestionsList } from './question-management/components/all-questions-list/all-questions-list';
import { Symbols } from './question-management/pages/symbols/symbols';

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
    component: CreateQuestionComponent
  },
  {
    path:'uploadbulk',
    component: BulkUploadComponent
  },
  {
    path: 'question-bank-dashboard',
    component: QuestionBankDashboard
  },
  {
    path: 'all-questions',
    component: AllQuestionsList
  },
  {
    path: 'symbols',
    component: Symbols
  }
];

