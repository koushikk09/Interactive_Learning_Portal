import { Routes } from '@angular/router';

export const routes: Routes = [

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
        .then(m => m.BuyCoursesComponent),
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/course-management/student/components/select-exam/select-exam')
            .then(m => m.SelectExamComponent)
      },
      {
        path: 'courses/:exam/:type', loadComponent: () => import('./features/course-management/student/components/course-list/course-list')
          .then(m => m.CourseListComponent)
      }
    ]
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
  },
  {
    path: 'test-generator',
    loadChildren: () =>
      import('./features/test-generator/test-generator.routes')
        .then(m => m.TEST_GENERATOR_ROUTES)
  },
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
    path: 'login',
    loadComponent: () =>
      import('./features/authentication/pages/login/login.component')
        .then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/authentication/pages/register/role-selection.component')
        .then(m => m.RoleSelectionComponent)
  },
  {
    path: 'register/student',
    loadComponent: () =>
      import('./features/authentication/pages/register/student-register/student-register.component')
        .then(m => m.StudentRegisterComponent)
  },
  {
    path: 'register/instructor',
    loadComponent: () =>
      import('./features/authentication/pages/register/instructor-register/instructor-register.component')
        .then(m => m.InstructorRegisterComponent)
  },
  {
    path: 'register/admin',
    loadComponent: () =>
      import('./features/authentication/pages/register/admin-register/admin-register.component')
        .then(m => m.AdminRegisterComponent)
  },

  // ✅ NEW: Email verification success page
  // Backend should redirect to this URL after user clicks the email link
  // e.g. https://yoursite.com/verify-email?email=user@gmail.com
  {
    path: 'verify-email',
    loadComponent: () =>
      import('./features/authentication/pages/email-verified/email-verified.component')
        .then(m => m.EmailVerifiedComponent)
  },

  {
    path: 'student/dashboard',
    loadComponent: () =>
      import('./features/dashboards/student-dashboard/student-dashboard.component')
        .then(m => m.StudentDashboardComponent)
  },
  {
    path: 'parent/dashboard',
    loadComponent: () =>
      import('./features/dashboards/parent-dashboard/parent-dashboard.component')
        .then(m => m.ParentDashboardComponent)
  },

  {
    path: '**',
    redirectTo: 'home'
  }
];
