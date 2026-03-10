import { Routes } from '@angular/router';
import { QuestionBankDashboard } from './pages/question-bank-dashboard/question-bank-dashboard';
import { CreateQuestionComponent } from './pages/question-creation/create-question.component/create-question.component';
import { BulkUploadComponent } from './pages/upload-bulk-questions.component/upload-bulk-questions.component';
import { AllQuestionsList } from './components/all-questions-list/all-questions-list';
import { questionPasswordGuard } from './guards/question-password.guard';
import { QuestionResolver } from './resolvers/question.resolver';

export const QUESTION_MANAGEMENT_ROUTES: Routes = [
  {
    path: '',
    canActivate: [questionPasswordGuard],
    component: QuestionBankDashboard
  },
  {
    path: 'create-question',
   // canActivate: [questionPasswordGuard],
    component: CreateQuestionComponent
  },
  {
  path: 'create-question/:questionNumber',
  component: CreateQuestionComponent,
   resolve: {
    question: QuestionResolver
  }
}
  ,
  {
    path: 'upload-bulk',
    
    component: BulkUploadComponent
  },
  {
    path: 'all-questions',
    component: AllQuestionsList
  }
];