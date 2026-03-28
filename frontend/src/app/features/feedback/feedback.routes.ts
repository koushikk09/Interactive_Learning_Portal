import { Routes } from '@angular/router';

export const feedbackRoutes: Routes = [

  // ✅ Test Feedback
  {
    path: 'test/:testId',
    loadComponent: () =>
      import('./student/pages/test-feedback/test-feedback')
        .then(m => m.TestFeedbackComponent),
  },

  // ✅ Course Feedback
  {
    path: 'course/:courseId',
    loadComponent: () =>
      import('./student/pages/course-feedback/course-feedback')
        .then(m => m.CourseFeedbackComponent),
  },

  // ✅ Application Feedback
  {
    path: 'application',
    loadComponent: () =>
      import('./student/pages/application-feedback/application-feedback')
        .then(m => m.ApplicationFeedbackComponent),
  },
  {
    path:'parent',
    loadComponent :()=>
      import('./parent/pages/parent-feedback/parent-feedback')
    .then(m => m.ParentFeedbackComponent)
  },
   {
    path:'admin',
    loadComponent :()=>
      import('./admin/pages/admin-feedback/admin-feedback')
    .then(m => m.AdminFeedbackComponent)
  }

];