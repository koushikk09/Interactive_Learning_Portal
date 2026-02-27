import { Routes } from '@angular/router';
import { NotificationsDashboard } from
'./features/notifications/pages/notifications-dashboard/notifications-dashboard';
export const routes: Routes = [
     {
    path: 'test-generator',
    loadChildren: () =>
      import('./features/test-generator/test-generator.routes')
        .then(m => m.TEST_GENERATOR_ROUTES)
    },
{
    path: 'doubts',
    loadChildren: () =>
      import('./features/doubt-clarification/doubt.routes')
        .then(m => m.DOUBT_ROUTES)
<<<<<<< HEAD
  },

<<<<<<< Updated upstream


=======
  }


>>>>>>> e82ff0d0ec42c139c28888e38157e7919fbaefd8
=======
export const routes: Routes = [

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  {
    path: 'login',
    loadComponent: () =>
      import('./features/authentication/pages/login/login.component')
        .then(m => m.LoginComponent)
  },

  {
    path: '',
    loadChildren: () =>
      import('./features/authentication/authentication.routes')
        .then(m => m.authenticationRoutes)
  }

>>>>>>> Stashed changes
];
