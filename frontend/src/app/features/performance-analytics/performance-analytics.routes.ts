/**
 * @author srujana
 * @purpose Route definitions for performance analytics module
 * This file contains routing configuration for all performance analytics features and pages
 */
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
  path: 'student-dashboard',
  loadComponent: () =>
    import('./features/student-dashboard/pages/student-dashboard/student-dashboard')
    .then(m => m.StudentDashboard)
},
  
  {
    path: '',
    redirectTo: 'student-dashboard',
    pathMatch: 'full'
  }

];