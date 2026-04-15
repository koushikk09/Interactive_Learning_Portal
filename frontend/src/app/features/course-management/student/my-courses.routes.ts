import { Routes } from '@angular/router';

export const MY_COURSES_ROUTES: Routes = [

  // ✅ My Courses Landing
  {
    path: '',
    loadComponent: () =>
      import('./components/my-courses/my-courses/my-courses')
        .then(m => m.MyCourses)
  },

  // ✅ Topics (from MyCourses / Combo)
  {
    path: 'courses/:subjectId/topics',
    loadComponent: () =>
      import('./components/my-courses/topics/topics')
        .then(m => m.TopicsComponent)
  },

  // ✅ Chapters (from Topics)
  {
    path: 'courses/topics/:topicId/chapters',
    loadComponent: () =>
      import('./components/my-courses/chapters/chapters')
        .then(m => m.ChaptersComponent)
  },

  // ✅ Videos (from Chapters)
  {
    path: 'courses/chapters/:chapterId/videos',
    loadComponent: () =>
      import('./components/my-courses/video/video')
        .then(m => m.VideoPlayerComponent)
  },

  // ✅ Combo Course
  {
    path: 'courses/combo/:courseId',
    loadComponent: () =>
      import('./components/my-courses/combo-course/combo-course')
        .then(m => m.ComboCourseComponent)
  }

];