import { Routes } from '@angular/router';

/**
 * Lazy loaded routes for performance analytics module
 */

export const PERFORMANCE_ANALYTICS_ROUTES: Routes = [

  {
    path: 'test-report',
    loadComponent: () =>
      import('./features/test-report/pages/test-report/test-report')
        .then(m => m.TestReport)
  },
  {
    path: 'testreport',
    loadComponent: () =>
      import('./features/test-report/pages/test-report/test-report')
        .then(m => m.TestReport)
  },
  {
    path: '',
    redirectTo: 'test-report',
    pathMatch: 'full'
  }

];