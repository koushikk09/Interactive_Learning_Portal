import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'home',
    pathMatch: 'full'
  },

  {
    path: 'home',
    loadComponent: () =>
      import('./features/authentication/pages/landing/landing.component')
        .then(m => m.LandingComponent)
  },

  {
    path: '',
    loadChildren: () =>
      import('./features/authentication/authentication.routes')
        .then(m => m.authenticationRoutes)
  },



  {
    path: 'doubts',
    loadChildren: () =>
      import('./features/doubt-clarification/doubt.routes')
        .then(m => m.DOUBT_ROUTES)
  },
  {
    path: 'buy-courses',
    loadComponent: () =>
      import('./features/course-management/student/components/buy-courses/buy-courses')
        .then(m => m.BuyCoursesComponent)
  },
  {
    path: 'my-courses',
    loadComponent: () =>
      import('./features/course-management/student/components/my-courses/my-courses')
        .then(m => m.MyCoursesComponent),
    
    },
  {
    path:'course/:courseId',
    loadComponent: () =>
      import('./features/course-management/student/components/subject/subject')
        .then(m => m.SubjectsComponent)
  }
];
