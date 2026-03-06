import { Routes } from '@angular/router';
import { StudentDoubtHome } from './student/pages/student-doubts-home/student-doubts-home';
import { SubjectDoubts } from './student/pages/student-subject-doubts/student-subject-doubts';

export const DOUBT_ROUTES: Routes = [

  // ================= STUDENT =================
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
  },

  // ================= TEACHER =================
  {
    path: 'teacher/:teacherId',
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./teacher/pages/teacher-doubt-home/teacher-doubt-home')
            .then(m => m.TeacherDoubtHome)
      },
      {
        path: 'subject/:subjectId',
        loadComponent: () =>
          import('./teacher/pages/teacher-subject-doubts/teacher-subject-doubts')
            .then(m => m.TeacherSubjectDoubts)
      },
      {
        path: 'doubt/:doubtId',
        loadComponent: () =>
          import('./teacher/pages/teacher-doubt-detail/teacher-doubt-detail')
            .then(m => m.TeacherDoubtDetail)
      }
    ]
  }

];