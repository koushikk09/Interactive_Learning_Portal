import { Routes } from '@angular/router';

export const MY_COURSES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./components/my-courses/my-courses/my-courses').then(
        m => m.MyCoursesComponent
      )
  },
  {
    path: 'topics/:subjectId',
    loadComponent: () =>
      import('./components/my-courses/topics/topics').then(
        m => m.TopicsComponent
      )
  },
  {
    path: 'chapters/:topicId',
    loadComponent: () =>
      import('./components/my-courses/chapters/chapters').then(
        m => m.ChaptersComponent
      )
  },
  {
    path: 'video/:chapterId',
    loadComponent: () =>
      import('./components/my-courses/video/video').then(
        m => m.VideoPlayerComponent
      )
  },
  {
    path: 'combo/:courseId',
    loadComponent: () =>
      import('./components/my-courses/combo-course/combo-course').then(
        m => m.ComboCourseComponent
      )
  }
];
