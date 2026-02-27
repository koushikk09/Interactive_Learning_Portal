import { Routes } from '@angular/router';
import { AuthLayoutComponent } from './components/auth-layout/auth-layout.component';

export const authenticationRoutes: Routes = [
  {
    path: '',
    component: AuthLayoutComponent,
    children: [

      {
        path: 'home',
        loadComponent: () =>
          import('./pages/landing/landing.component')
            .then(m => m.LandingComponent)
      },

      {
        path: 'login',
        loadComponent: () =>
          import('./pages/login/login.component')
            .then(m => m.LoginComponent)
      },

      {
        path: 'register',
        loadComponent: () =>
          import('./pages/register/role-selection.component')
            .then(m => m.RoleSelectionComponent)
      },

      {
        path: 'register/student',
        loadComponent: () =>
          import('./pages/register/student-register/student-register.component')
            .then(m => m.StudentRegisterComponent)
      },

      {
        path: 'register/student-otp',
        loadComponent: () =>
          import('./pages/register/student-otp/student-otp.component')
            .then(m => m.StudentOtpComponent)
      },

      {
        path: 'register/instructor',
        loadComponent: () =>
          import('./pages/register/instructor-register/instructor-register.component')
            .then(m => m.InstructorRegisterComponent)
      },

      {
        path: 'register/instructor-otp',
        loadComponent: () =>
          import('./pages/register/instructor-otp/instructor-otp.component')
            .then(m => m.InstructorOtpComponent)
      },

      {
        path: 'register/admin',
        loadComponent: () =>
          import('./pages/register/admin-register/admin-register.component')
            .then(m => m.AdminRegisterComponent)
      },

      {
        path: 'register/admin-otp',
        loadComponent: () =>
          import('./pages/register/admin-otp/admin-otp.component')
            .then(m => m.AdminOtpComponent)
      },

      {
        path: '**',
        redirectTo: 'home'
      }

    ]
  }
];
