import { Routes } from '@angular/router';
import { CourseListComponent } from './components/instructor-course-list/instructor-course-list';
import { TopicsComponent } from './components/instructor-topics/instructor-topics';
import { ChaptersComponent } from './components/instructor-chapters/instructor-chapters';

export const routes: Routes = [
  { path: '', component: CourseListComponent },
  { path: 'topics/:subjectId', component: TopicsComponent },
  { path: 'chapters/:topicId', component: ChaptersComponent }
];