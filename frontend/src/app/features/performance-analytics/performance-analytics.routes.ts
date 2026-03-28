/**
 * @author srujana
 * @purpose Route definitions for performance analytics module
 * This file contains routing configuration for all performance analytics features and pages
 */
import { Routes } from '@angular/router';
import { AnalyticsSignalStore } from './store/analytics.signal-store';
import { ParentAnalyticsSignalStore } from './store/parent-analytics.signal-store';
import { roleGuard } from '../../core/guards/role.guard';

/**
 * Lazy loaded routes for performance analytics module
 */

export const PERFORMANCE_ANALYTICS_ROUTES: Routes = [

  {
    path: 'test-report',
    loadComponent: () =>
      import('./features/test-report/pages/test-report/test-report')
        .then(m => m.TestReport),
    providers: [AnalyticsSignalStore]
  },
  {
    path: 'student-dashboard',
    loadComponent: () =>
      import('./features/student-dashboard/pages/student-dashboard/student-dashboard')
        .then(m => m.StudentDashboard),
    providers: [AnalyticsSignalStore]
  },
  {
    path: 'parent-dashboard',
    loadComponent: () =>
      import('./features/parent-dashboard/pages/parent-dashboard/parent-dashboard')
        .then(m => m.ParentDashboard),
    providers: [ParentAnalyticsSignalStore],
    // canActivate: [roleGuard],
    // data: { role: 'PARENT' }
  },
  
  {
    path: '',
    redirectTo: 'student-dashboard',
    pathMatch: 'full'
  }

];