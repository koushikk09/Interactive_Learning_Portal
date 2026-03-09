import { Routes } from '@angular/router';
import { AuthLayoutComponent } from './components/auth-layout/auth-layout.component';

export const authenticationRoutes: Routes = [
  {
    path: '',
    component: AuthLayoutComponent,
    children: [
      {
        path: 'login',
        loadComponent: () =>
          import('./pages/login/login.component')
            .then(m => m.LoginComponent)
      },
      {
        path: 'register/student',
        loadComponent: () =>
          import('./pages/register/student-register/student-register.component')
            .then(m => m.StudentRegisterComponent)
      },
      {
        path: 'register/instructor',
        loadComponent: () =>
          import('./pages/register/instructor-register/instructor-register.component')
            .then(m => m.InstructorRegisterComponent)
      },
      {
        path: 'register/admin',
        loadComponent: () =>
          import('./pages/register/admin-register/admin-register.component')
            .then(m => m.AdminRegisterComponent)
      },
      {
        path: 'reset-password',
        loadComponent: () =>
          import('./pages/reset-password/reset-password.component')
            .then(m => m.ResetPasswordComponent)
      },

      {
      path: 'verify-success',
      loadComponent: () =>
        import('./pages/verify-success/verify-success.component')
          .then(m => m.VerifySuccessComponent)
      },

      {
        path: '',
        redirectTo: 'login',
        pathMatch: 'full'
      }
    ]
  }
];
