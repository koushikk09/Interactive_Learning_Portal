
import { Routes } from '@angular/router';
import { TestGeneratorPageComponent } from './dashboard/pages/test-generator-page.component/test-generator-page.component';
import { ExamPageComponent } from './shared/components/exam-page.component/exam-page.component';
import { ScheduledTestsInstructions } from './scheduled-tests/components/scheduled-tests-instructions copy/scheduled-tests-instructions';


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
  }
];

