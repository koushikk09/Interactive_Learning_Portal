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

      // ADD RESET PASSWORD BEFORE THE CATCH-ALL ROUTE
      {
        path: 'reset-password',
        loadComponent: () =>
          import('./pages/reset-password/reset-password.component')
            .then(m => m.ResetPasswordComponent)
      },


      {
        path: 'reset-password',
        loadComponent: () =>
        import('./pages/reset-password/reset-password.component')
        .then(m => m.ResetPasswordComponent)
      },


      {
        path: '**',
        redirectTo: 'login'
      }
    ]
  }
];
