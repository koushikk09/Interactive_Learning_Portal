import { Routes } from '@angular/router';
import { roleGuard } from './core/guards/role.guard';
import { authGuard } from './core/guards/auth.guards';

export const routes: Routes = [

  { path: 'verify-success', loadComponent: () => import('./features/authentication/pages/verify-success/verify-success.component').then(m => m.VerifySuccessComponent) },

  // ── AUTH ──
  { path: 'login',             loadComponent: () => import('./features/authentication/pages/login/login.component').then(m => m.LoginComponent) },
  { path: 'register',          loadComponent: () => import('./features/authentication/pages/register/role-selection.component').then(m => m.RoleSelectionComponent) },
  { path: 'register/student',  loadComponent: () => import('./features/authentication/pages/register/student-register/student-register.component').then(m => m.StudentRegisterComponent) },
  { path: 'register/instructor', loadComponent: () => import('./features/authentication/pages/register/instructor-register/instructor-register.component').then(m => m.InstructorRegisterComponent) },
  { path: 'register/admin',    loadComponent: () => import('./features/authentication/pages/register/admin-register/admin-register.component').then(m => m.AdminRegisterComponent) },
  { path: 'reset-password',    loadComponent: () => import('./features/authentication/pages/reset-password/reset-password.component').then(m => m.ResetPasswordComponent) },

  // ── PARENT LAYOUT (sidebar + topbar static) ──
  {
    path: 'parent',
    loadComponent: () =>
<<<<<<< HEAD
      import('./features/authentication/pages/verify-success/verify-success.component')
        .then(m => m.VerifySuccessComponent)
  },

  // ================= AUTH =================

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

  // STUDENT REGISTER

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

  //  DASHBOARDS

  {
    path: 'dashboard/student',
    canActivate:[authGuard,roleGuard],
    data:{role: 'STUDENT'},
    loadComponent: () =>
      import('./features/dashboards/dashboard-student/student-dashboard.component')
        .then(m => m.StudentDashboardComponent)
  },

  {
    path: 'dashboard/parent',
    canActivate:[authGuard,roleGuard],
    data:{role:'PARENT'},
    loadComponent: () =>
      import('./features/dashboards/dashboard-parent/parent-dashboard.component')
        .then(m => m.ParentDashboardComponent)
  },

  {
    path: 'dashboard/teacher',
    canActivate:[authGuard,roleGuard],
    data:{role:'TEACHER'},
    loadComponent: ()=>
      import('./features/dashboards/dashboard-instructor/instructor-dashboard.component')
      .then(m=>m.DashboardInstructorComponent)
  },
  {
    path: 'dashboard/admin',
    canActivate:[authGuard,roleGuard],
    data:{role:'ADMIN'},
    loadComponent: ()=>
      import('./features/dashboards/dashboard-admin/admin-dashboard.component')
      .then(m=>m.AdminDashboardComponent)
  },

  // LANDING

  {
    path: 'home',
    loadComponent: () =>
      import('./features/authentication/pages/landing/landing.component')
        .then(m => m.LandingComponent)
  },

  // FEATURES

  {
    path: 'doubts',
    loadChildren: () =>
      import('./features/doubt-clarification/doubt.routes')
        .then(m => m.DOUBT_ROUTES)
  },

  // LIVE CLASSES
  {
    path: 'live',
    loadChildren: () =>
      import('./features/live-classes/live-classes.routes')
        .then(m => m.LIVE_CLASSES_ROUTES)
  },
  {
    path: 'buy-courses',
    loadComponent: () =>
      import('./features/course-management/student/components/buy-courses/buy-courses')
        .then(m => m.BuyCoursesComponent)
=======
      import('./features/dashboards/dashboard-parent/parent-layout.component')
        .then(m => m.ParentLayoutComponent),
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/dashboards/dashboard-parent/parent-dashboard.component')
            .then(m => m.ParentDashboardComponent)
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
>>>>>>> 3bcbcade9b183ceaa0b7dfc7da398ab61f8fb4a2
  },

  // ── STUDENT LAYOUT (sidebar + topbar static, content changes) ──
  {
<<<<<<< HEAD
    path: 'buy-courses/courses/:typeId',
    loadComponent: () =>
      import('./features/course-management/student/components/course-list/course-list')
        .then(m => m.CourseListComponent)
  },




  // {
  //   path: 'my-courses',
  //   loadComponent: () =>
  //     import('./features/course-management/student/components/my-courses/my-courses')
  //       .then(m => m.MyCoursesComponent)
  // },

  // {
  //   path: 'course/:courseId',
  //   loadComponent: () =>
  //     import('./features/course-management/student/components/subject/subject')
  //       .then(m => m.SubjectsComponent)
  // },

  {
    path: 'test-generator',
    loadChildren: () =>
      import('./features/test-generator/test-generator.routes')
        .then(m => m.TEST_GENERATOR_ROUTES)
  },

  {
    path: 'analytics',
    loadChildren: () =>
      import('./features/performance-analytics/performance-analytics.routes')
        .then(m => m.PERFORMANCE_ANALYTICS_ROUTES)
  },




  {
    path: 'notifications',
    loadChildren: () =>
      import('./features/notifications/notifications.routes')
        .then(m => m.NotificationsRoutes)
  },


  {
  path: 'student/dashboard',
=======
    path: 'student',
    loadComponent: () =>
      import('./features/dashboards/dashboard-student/student-layout.component')
        .then(m => m.StudentLayoutComponent),
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/dashboards/dashboard-student/student-dashboard.component')
            .then(m => m.StudentDashboardComponent)
      },
      {
        path: 'notes',
        loadComponent: () =>
          import('./features/notes/notes.component')
            .then(m => m.NotesComponent)
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // ── OTHER DASHBOARDS (untouched) ──
  { path: 'dashboard/student',  canActivate: [authGuard, roleGuard], data: { role: 'STUDENT' }, loadComponent: () => import('./features/dashboards/dashboard-student/student-dashboard.component').then(m => m.StudentDashboardComponent) },
  { path: 'dashboard/parent',   canActivate: [authGuard, roleGuard], data: { role: 'PARENT'  }, loadComponent: () => import('./features/dashboards/dashboard-parent/parent-dashboard.component').then(m => m.ParentDashboardComponent) },
  {
  path: 'instructor/dashboard',
>>>>>>> 3bcbcade9b183ceaa0b7dfc7da398ab61f8fb4a2
  loadComponent: () =>
    import('./features/dashboards/dashboard-instructor/instructor-dashboard.component')
      .then(m => m.DashboardInstructorComponent)
},
  { path: 'dashboard/admin',    canActivate: [authGuard, roleGuard], data: { role: 'ADMIN'   }, loadComponent: () => import('./features/dashboards/dashboard-admin/admin-dashboard.component').then(m => m.AdminDashboardComponent) },

  // ── LANDING ──
  { path: 'home', loadComponent: () => import('./features/authentication/pages/landing/landing.component').then(m => m.LandingComponent) },

  // ── FEATURES ──
  { path: 'doubts',       loadChildren: () => import('./features/doubt-clarification/doubt.routes').then(m => m.DOUBT_ROUTES) },
  { path: 'live',         loadChildren: () => import('./features/live-classes/live-classes.routes').then(m => m.LIVE_CLASSES_ROUTES) },
  { path: 'test-generator', loadChildren: () => import('./features/test-generator/test-generator.routes').then(m => m.TEST_GENERATOR_ROUTES) },
  { path: 'analytics',    loadChildren: () => import('./features/performance-analytics/performance-analytics.routes').then(m => m.PERFORMANCE_ANALYTICS_ROUTES) },
  { path: 'notifications', loadChildren: () => import('./features/notifications/notifications.routes').then(m => m.NotificationsRoutes) },

  {
    path: 'buy-courses',
    loadComponent: () => import('./features/course-management/student/components/buy-courses/buy-courses').then(m => m.BuyCoursesComponent),
    children: [
      { path: '', loadComponent: () => import('./features/course-management/student/components/select-exam/select-exam').then(m => m.SelectExamComponent) },
      { path: 'courses/:exam/:type', loadComponent: () => import('./features/course-management/student/components/course-list/course-list').then(m => m.CourseListComponent) }
    ]
  },

  { path: 'my-courses',      loadComponent: () => import('./features/course-management/student/components/my-courses/my-courses').then(m => m.MyCoursesComponent) },
  { path: 'course/:courseId', loadComponent: () => import('./features/course-management/student/components/subject/subject').then(m => m.SubjectsComponent) },

  // ── DEFAULTS ──
  { path: '',   redirectTo: 'home', pathMatch: 'full' },
  { path: '**', redirectTo: 'home' }
];
