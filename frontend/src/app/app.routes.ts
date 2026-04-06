import { Routes } from '@angular/router';
import { roleGuard } from './core/guards/role.guard';
import { authGuard } from './core/guards/auth.guards';
import { liveClassesGuard } from './features/live_classes/live-classes.guard';

export const routes: Routes = [

  // ───────── DEFAULT ─────────
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'student-dashboard', redirectTo: 'student/live-classes', pathMatch: 'full' },

  // ───────── LANDING ─────────
  {
    path: 'home',
    loadComponent: () =>
      import('./features/authentication/pages/landing/landing.component')
        .then(m => m.LandingComponent)
  },

  // ───────── AUTH ─────────
  {
    path: 'login',
    loadComponent: () =>
      import('./features/authentication/pages/login/login.component')
        .then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/authentication/pages/register/role-selection.component')
        .then(m => m.RoleSelectionComponent)
  },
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
  {
    path: 'verify-success',
    loadComponent: () =>
      import('./features/authentication/pages/verify-success/verify-success.component')
        .then(m => m.VerifySuccessComponent)
  },

  // ───────── EXAM (full-screen, no layout) ─────────
  {
    path: 'exam/scheduled-tests/instructions/:testId',
    loadComponent: () =>
      import('./features/test-generator/scheduled-tests/components/student/scheduled-tests-instructions copy/scheduled-tests-instructions')
        .then(m => m.ScheduledTestsInstructions)
  },
  {
    path: 'exam/scheduled-tests/:scheduledTestId/attempt/:runnerTestId',
    loadComponent: () =>
      import('./features/test-generator/scheduled-tests/pages/student/scheduled-test-attempt/scheduled-test-attempt')
        .then(m => m.ScheduledTestAttemptPage)
  },
  {
    path: 'exam/scheduled-tests/:scheduledTestId/results/:attemptId',
    loadComponent: () =>
      import('./features/test-generator/scheduled-tests/pages/student/scheduled-test-results/scheduled-test-results')
        .then(m => m.ScheduledTestResultsPage)
  },
  {
    path: 'exam/custom-test/:testId',
    loadComponent: () =>
      import('./features/test-generator/custom-tests/pages/custom-tests-attempt/custom-tests-attempt/custom-tests-attempt')
        .then(m => m.CustomTestsAttempt)
  },
  {
    path: 'exam/custom-test/:testId/results/:attemptId',
    loadComponent: () =>
      import('./features/test-generator/custom-tests/pages/custom-tests-results/custom-tests-results/custom-tests-results')
        .then(m => m.CustomTestsResults)
  },
  {
    path: 'exam/practice-test/:testId',
    loadComponent: () =>
      import('./features/test-generator/practice-tests/pages/practice-test-attempt/practice-test-attempt')
        .then(m => m.PracticeTestAttempt)
  },
  {
    path: 'exam/practice-test/:testId/results/:attemptId',
    loadComponent: () =>
      import('./features/test-generator/practice-tests/pages/practice-test-results/practice-test-results')
        .then(m => m.PracticeTestResults)
  },

  // ───────── LIVE SESSIONS (outside layout, full-screen) ─────────
 
  {
    path: 'live-classes/student',
    canActivate: [liveClassesGuard],
    data: { roles: ['student'] },
    loadComponent: () =>
      import('./features/live_classes/pages/student-dashboard/student-dashboard.component')
        .then(m => m.StudentDashboardComponent)
  },
  {
    path: 'live-classes/teacher',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/pages/teacher-dashboard/teacher-dashboard.component')
        .then(m => m.TeacherDashboardComponent)
  },
  {
    path: 'live-classes/instructor',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/pages/teacher-dashboard/teacher-dashboard.component')
        .then(m => m.TeacherDashboardComponent)
  },
  {
    path: 'live-classes/teacher/schedule',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-classes/teacher/schedule/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-classes/instructor/schedule',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-classes/instructor/schedule/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-sessions/student',
    canActivate: [liveClassesGuard],
    data: { roles: ['student'] },
    loadComponent: () =>
      import('./features/live_classes/pages/student-dashboard/student-dashboard.component')
        .then(m => m.StudentDashboardComponent)
  },
  {
    path: 'live-sessions/teacher',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/pages/teacher-dashboard/teacher-dashboard.component')
        .then(m => m.TeacherDashboardComponent)
  },
  {
    path: 'live-sessions/instructor',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/pages/teacher-dashboard/teacher-dashboard.component')
        .then(m => m.TeacherDashboardComponent)
  },
  {
    path: 'live-sessions/teacher/schedule',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-sessions/teacher/schedule/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-sessions/instructor/schedule',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-sessions/instructor/schedule/:id',
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
    loadComponent: () =>
      import('./features/live_classes/components/schedule-live-class/schedule-live-class.component')
        .then(m => m.ScheduleLiveClassComponent)
  },
  {
    path: 'live-classes',
    loadChildren: () =>
      import('./features/live_classes/live-classes.routes')
        .then(m => m.LIVE_CLASSES_ROUTES)
  },
  {
    path: 'live-sessions',
    loadChildren: () =>
      import('./features/live_classes/live-classes.routes')
        .then(m => m.LIVE_CLASSES_ROUTES)
  },

  {
    path: 'live/:id/:role',
    canActivate: [liveClassesGuard],
    loadComponent: () =>
      import('./features/live_classes/components/live-room/live-room.component')
        .then(m => m.LiveRoomComponent)
  },

  // ───────── STUDENT ─────────
  {
    path: 'student',
    canActivate: [authGuard, roleGuard],
    data: { role: 'STUDENT' },
    loadComponent: () =>
      import('./features/dashboards/dashboard-student/student-layout.component')
        .then(m => m.StudentLayoutComponent),
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', loadComponent: () => import('./features/dashboards/dashboard-student/student-dashboard.component').then(m => m.StudentDashboardComponent) },
      { path: 'notes', loadComponent: () => import('./features/notes/notes.component').then(m => m.NotesComponent) },
      { path: 'profile', loadComponent: () => import('./features/dashboards/profile/profile.component').then(m => m.ProfileComponent) },
      { path: 'my-courses', loadComponent: () => import('./features/course-management/student/components/my-courses/my-courses').then(m => m.MyCourses) },
      { path: 'live-classes', canActivate: [liveClassesGuard], data: { roles: ['student'] }, loadChildren: () => import('./features/live_classes/pages/student-dashboard/student-live-classes.routes').then(m => m.STUDENT_LIVE_CLASSES_ROUTES) },
      { path: 'doubts', loadChildren: () => import('./features/doubt-clarification/doubt.routes').then(m => m.DOUBT_ROUTES) },
      { path: 'analytics', loadChildren: () => import('./features/performance-analytics/performance-analytics.routes').then(m => m.PERFORMANCE_ANALYTICS_ROUTES) },
      { path: 'notifications', loadChildren: () => import('./features/notifications/notifications.routes').then(m => m.NotificationsRoutes) },
      { path: 'buy-courses', loadChildren: () => import('./features/course-management/student/buy-courses.routes').then(m => m.BUY_COURSES_ROUTES) },
      { path: 'test-generator', loadChildren: () => import('./features/test-generator/test-generator.routes').then(m => m.STUDENT_TEST_GENERATOR_ROUTES) },
      { path: 'feedback', loadChildren: () => import('./features/feedback/feedback.routes').then(m => m.feedbackRoutes) },
    ]
  },

  // ───────── PARENT ─────────
  {
    path: 'parent',
    canActivate: [authGuard, roleGuard],
    data: { role: 'PARENT' },
    loadComponent: () =>
      import('./features/dashboards/dashboard-parent/parent-layout.component')
        .then(m => m.ParentLayoutComponent),
    children: [

      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', loadComponent: () => import('./features/dashboards/dashboard-parent/parent-dashboard.component').then(m => m.ParentDashboardComponent) },
      { path: 'profile', loadComponent: () => import('./features/dashboards/profile/profile.component').then(m => m.ProfileComponent) },
      { path: 'analytics', loadChildren: () => import('./features/performance-analytics/performance-analytics.routes').then(m => m.PERFORMANCE_ANALYTICS_ROUTES) },
      { path: 'feedback', loadChildren: () => import('./features/feedback/feedback.routes').then(m => m.feedbackRoutes) },
      { path: 'dashboard', loadComponent: () => import('./features/dashboards/dashboard-parent/parent-dashboard.component').then(m => m.ParentDashboardComponent) },
      { path: 'profile', loadComponent: () => import('./features/dashboards/profile/profile.component').then(m => m.ProfileComponent) },
      { path: 'analytics', loadChildren: () => import('./features/performance-analytics/performance-analytics.routes').then(m => m.PERFORMANCE_ANALYTICS_ROUTES) },
      { path: 'notifications', loadChildren: () => import('./features/notifications/notifications.routes').then(m => m.NotificationsRoutes) },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },

    ]
  },

  // ───────── INSTRUCTOR ─────────
  {
    path: 'instructor',
    canActivate: [authGuard, roleGuard],
    data: { role: 'TEACHER' },
    loadComponent: () =>
      import('./features/dashboards/dashboard-instructor/instructor-layout.component')
        .then(m => m.InstructorLayoutComponent),
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', loadComponent: () => import('./features/dashboards/dashboard-instructor/instructor-dashboard.component').then(m => m.DashboardInstructorComponent) },
      { path: 'courses', loadChildren: () => import('./features/course-management/instructor/instructor.routes').then(m => m.routes) },
      { path: 'live-sessions', canActivate: [liveClassesGuard], data: { roles: ['teacher'] }, loadComponent: () => import('./features/live_classes/pages/teacher-dashboard/teacher-dashboard.component').then(m => m.TeacherDashboardComponent) },
      { path: 'live-sessions/schedule', canActivate: [liveClassesGuard], data: { roles: ['teacher'] }, loadComponent: () => import('./features/live_classes/components/schedule-live-class/schedule-live-class.component').then(m => m.ScheduleLiveClassComponent) },
      { path: 'live-sessions/schedule/:id', canActivate: [liveClassesGuard], data: { roles: ['teacher'] }, loadComponent: () => import('./features/live_classes/components/schedule-live-class/schedule-live-class.component').then(m => m.ScheduleLiveClassComponent) },
      { path: 'live-classes', canActivate: [liveClassesGuard], data: { roles: ['teacher'] }, loadComponent: () => import('./features/live_classes/pages/teacher-dashboard/teacher-dashboard.component').then(m => m.TeacherDashboardComponent) },
      { path: 'live-classes/schedule', canActivate: [liveClassesGuard], data: { roles: ['teacher'] }, loadComponent: () => import('./features/live_classes/components/schedule-live-class/schedule-live-class.component').then(m => m.ScheduleLiveClassComponent) },
      { path: 'live-classes/schedule/:id', canActivate: [liveClassesGuard], data: { roles: ['teacher'] }, loadComponent: () => import('./features/live_classes/components/schedule-live-class/schedule-live-class.component').then(m => m.ScheduleLiveClassComponent) },
      { path: 'profile', loadComponent: () => import('./features/dashboards/profile/profile.component').then(m => m.ProfileComponent) },
      { path: 'doubts', loadChildren: () => import('./features/doubt-clarification/doubt.routes').then(m => m.DOUBT_ROUTES) },
      { path: 'test-generator', loadChildren: () => import('./features/test-generator/test-generator.routes').then(m => m.INSTRUCTOR_TEST_GENERATOR_ROUTES) },
    ]
  },

  // ───────── ADMIN ─────────
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard],
    data: { role: 'ADMIN' },
    loadComponent: () =>
      import('./features/dashboards/dashboard-admin/admin-layout.component')
        .then(m => m.AdminLayoutComponent),
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', loadComponent: () => import('./features/dashboards/dashboard-admin/admin-dashboard.component').then(m => m.AdminDashboardComponent) },
      { path: 'profile', loadComponent: () => import('./features/dashboards/profile/profile.component').then(m => m.ProfileComponent) },
      { path: 'test-generator', loadChildren: () => import('./features/test-generator/test-generator.routes').then(m => m.ADMIN_TEST_GENERATOR_ROUTES) },
      { path: 'feedback', loadChildren: () => import('./features/feedback/feedback.routes').then(m => m.feedbackRoutes) },
      { path: 'courses', loadChildren: () => import('./features/course-management/admin/admin.routes').then(m => m.ADMIN_ROUTES) },
    ]
  },

  // ───────── GLOBAL FEATURES ─────────
  { path: 'doubts', loadChildren: () => import('./features/doubt-clarification/doubt.routes').then(m => m.DOUBT_ROUTES) },
  { path: 'live', loadChildren: () => import('./features/live_classes/live-classes.routes').then(m => m.LIVE_CLASSES_ROUTES) },
  { path: 'analytics', loadChildren: () => import('./features/performance-analytics/performance-analytics.routes').then(m => m.PERFORMANCE_ANALYTICS_ROUTES) },
  { path: 'notifications', loadChildren: () => import('./features/notifications/notifications.routes').then(m => m.NotificationsRoutes) },

  // ───────── FALLBACK ─────────
  { path: '**', redirectTo: 'home' }

];
