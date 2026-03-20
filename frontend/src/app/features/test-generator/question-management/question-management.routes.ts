import { Routes } from '@angular/router';
import { QuestionBankDashboard } from './pages/question-bank-dashboard/question-bank-dashboard';
import { CreateQuestionComponent } from './pages/question-creation/create-question.component/create-question.component';
import { BulkUploadComponent } from './pages/upload-bulk-questions.component/upload-bulk-questions.component';
import { AllQuestionsList } from './components/all-questions-list/all-questions-list';
import { UpdateQuestionComponent } from './pages/update-question.component/update-question.component';


export const QUESTION_MANAGEMENT_ROUTES: Routes = [
  {
    path: '',
    component: QuestionBankDashboard,
     data: { breadcrumb: 'Question Bank' }
  },

  {
    path: 'create-question/:questionNumber',
     data: { breadcrumb: 'Create-Question' },
    component: CreateQuestionComponent
  },
  {
   path: 'update-question/:questionNumber',
   data: { breadcrumb: 'update-Question' },
   component: UpdateQuestionComponent
  },

  {
    path: 'create-question',
    data: { breadcrumb: 'Create-Question' },
    component: CreateQuestionComponent
  },

  {
    path: 'upload-bulk',
    data: { breadcrumb: 'Upload-Questions' },
    component: BulkUploadComponent
  },

  {
    path: 'all-questions',
    data: { breadcrumb: 'All Questions' },
    component: AllQuestionsList
  }
];