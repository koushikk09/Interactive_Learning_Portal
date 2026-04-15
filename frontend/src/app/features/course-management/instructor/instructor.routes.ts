import { Routes } from '@angular/router';

import { ChaptersComponent } from './components/instructor-chapters/instructor-chapters';
import { CourseListComponent } from './components/instructor-course-list/instructor-course-list';
import { TopicsComponent } from './components/instructor-topics/instructor-topics';

export const routes: Routes = [
  { path: '', component: CourseListComponent },
  {
    path: 'topics/:subjectId',
    data: { breadcrumb: 'topics' },
    children: [
      { path: '', component: TopicsComponent },
      {
        path: 'chapters/:topicId',
        component: ChaptersComponent,
        data: { breadcrumb: 'chapters' }
      }
    ]
  }
];
