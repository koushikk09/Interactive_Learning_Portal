import { Routes } from '@angular/router';
import { TestGeneratorPageComponent } from './pages/test-generator-page.component/test-generator-page.component';
import { ExamPageComponent } from './pages/exam-page.component/exam-page.component';


export const TEST_GENERATOR_ROUTES: Routes = [
  {
    path: '',
    component: TestGeneratorPageComponent
  },
  {
    path: 'exam/:examType',
    component: ExamPageComponent
  }
];