import { Routes } from '@angular/router';
import { StudentDoubtHome } from './student/pages/student-doubt-home/student-doubt-home';
import { SubjectDoubts } from './student/pages/student-subject-doubts/student-subject-doubts';
export const DOUBT_ROUTES: Routes = [
  {
    path: 'student/:studentId',
    children: [
      {
        path: '',
        component: StudentDoubtHome
      },
      {
  path: 'subject/:subjectId',
  component: SubjectDoubts
}
    ]
  }
];