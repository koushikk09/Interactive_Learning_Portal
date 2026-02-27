import { Routes } from '@angular/router';
import { AuthLayoutComponent } from './components/auth-layout/auth-layout.component';
import { InstructorRegisterComponent } from './pages/register/instructor-register/instructor-register.component';
import { InstructorOtpComponent } from './pages/register/instructor-otp/instructor-otp.component';
import { RoleSelectionComponent } from './pages/register/role-selection.component';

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
  component: InstructorRegisterComponent
},
{
  path: 'register/instructor-otp',
  component: InstructorOtpComponent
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
        path: 'register/student-otp',
            loadComponent: () =>
                 import('./pages/register/student-otp/student-otp.component')
                 .then(m => m.StudentOtpComponent)
    },

    {
  path: 'role-selection',
  component: RoleSelectionComponent
}

    ]
  }
];
