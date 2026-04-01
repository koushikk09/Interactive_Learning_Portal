import { Routes } from '@angular/router';
import { AdminCourseListComponent } from './components/admin-course-list/admin-course-list';
import { CreateCourseComponent } from './components/create-course/create-course';
import { ComboCourseListComponent } from './components/combo-course-list/combo-course-list';

export const ADMIN_ROUTES: Routes = [
  {
    path: '',
    component: AdminCourseListComponent
  },
  {
    path: 'create',
    component: CreateCourseComponent
  },
  {
    path: 'combo',
    component: ComboCourseListComponent
  }
];