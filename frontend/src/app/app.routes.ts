import { Routes } from '@angular/router';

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
  },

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
  }

];