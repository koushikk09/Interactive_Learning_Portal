import { Routes } from '@angular/router';

export const routes: Routes = [

  {
    path: 'doubts',
    loadChildren: () =>
      import('./features/doubt-clarification/doubt.routes')
        .then(m => m.DOUBT_ROUTES)
  }

,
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
  {
    path: 'register/student-otp',
    loadComponent: () =>
      import('./features/authentication/pages/register/student-otp/student-otp.component')
        .then(m => m.StudentOtpComponent)
  },
  {
    path: 'register/instructor-otp',
    loadComponent: () =>
      import('./features/authentication/pages/register/instructor-otp/instructor-otp.component')
        .then(m => m.InstructorOtpComponent)
  },
  {
    path: 'register/admin-otp',
    loadComponent: () =>
      import('./features/authentication/pages/register/admin-otp/admin-otp.component')
        .then(m => m.AdminOtpComponent)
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
