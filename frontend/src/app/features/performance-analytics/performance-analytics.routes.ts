/**
 * @author srujana
 * @purpose Route definitions for performance analytics module
 * This file contains routing configuration for all performance analytics features and pages
 */
import { Routes } from '@angular/router';
import { AnalyticsSignalStore } from './store/analytics.signal-store';

/**
 * Lazy loaded routes for performance analytics module
 */

export const PERFORMANCE_ANALYTICS_ROUTES: Routes = [

  {
    path: 'test-report/:attemptId',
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
    providers: [AnalyticsSignalStore]
  },
  {
    path: 'teacher-dashboard',
    loadComponent: () =>
      import('./features/teacher-dashboard/pages/teacher-dashboard/teacher-dashboard')
        .then(m => m.TeacherDashboard),
    providers: []
  },
  {
    path: 'admin-analytics',
    loadComponent: () =>
      import('./features/admin-dashboard/pages/admin-dashboard/admin-dashboard')
        .then(m => m.AdminDashboard),
    providers: []
  },
  {
    path: 'revenue-analytics',
    loadComponent: () =>
      import('./features/revenue-analytics/pages/revenue-analytics/revenue-analytics')
        .then(m => m.RevenueAnalytics),
    providers: []
  },
  
  {
    path: '',
    redirectTo: 'student-dashboard',
    pathMatch: 'full'
  }

];