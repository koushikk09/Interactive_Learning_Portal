import { Routes } from '@angular/router';

export const routes: Routes = [

  // ================= LOGIN =================
  {
    path: 'login',
    loadComponent: () =>
      import('./features/authentication/pages/login/login.component')
        .then(m => m.LoginComponent)
  },

  // ================= REGISTER =================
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
    path: 'reset-password',
    loadComponent: () =>
      import('./features/authentication/pages/reset-password/reset-password.component')
        .then(m => m.ResetPasswordComponent)
  },

  // ================= DEFAULT =================
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  {
    path: '**',
    redirectTo: 'login'
  }
];