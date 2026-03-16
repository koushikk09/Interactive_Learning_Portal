import { Routes } from '@angular/router';

export const BUY_COURSES_ROUTES: Routes = [

  {
    path: '',
    loadComponent: () =>
      import('../student/components/buy-courses/buy-courses')
        .then(m => m.BuyCoursesComponent)
  },

  {
    path: 'course-list/:examId/:typeId',
    loadComponent: () =>
      import('../student/components/course-list/course-list')
        .then(m => m.CourseListComponent)
  }

];