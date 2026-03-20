import { Routes } from '@angular/router';
import { QuestionBankDashboard } from './pages/question-bank-dashboard/question-bank-dashboard';
import { CreateQuestionComponent } from './pages/question-creation/create-question.component/create-question.component';
import { BulkUploadComponent } from './pages/upload-bulk-questions.component/upload-bulk-questions.component';
import { AllQuestionsList } from './components/all-questions-list/all-questions-list';
import { questionPasswordGuard } from './guards/question-password.guard';
import { UpdateQuestionComponent } from './pages/update-question.component/update-question.component';


export const QUESTION_MANAGEMENT_ROUTES: Routes = [
  {
    path: '',
    //canActivate: [questionPasswordGuard],
    component: QuestionBankDashboard,
     data: { breadcrumb: 'Question Bank' }
  },

  {
    path: 'create-question/:questionNumber',
    component: CreateQuestionComponent
  },
  {
  path: 'update-question/:questionNumber',
  component: UpdateQuestionComponent
},

  {
    path: 'create-question',
    component: CreateQuestionComponent
  },

  {
    path: 'upload-bulk',
    component: BulkUploadComponent
  },

  {
    path: 'all-questions',
    data: { breadcrumb: 'All Questions' },
    component: AllQuestionsList
  }
];