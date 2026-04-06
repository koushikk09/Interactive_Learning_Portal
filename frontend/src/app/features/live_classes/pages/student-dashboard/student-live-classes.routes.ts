import { Routes } from '@angular/router';
import { StudentDashboardComponent } from './student-dashboard.component';

export const routes: Routes = [
  { path: '', component: StudentDashboardComponent },
  { path: 'recording/:classId', component: StudentDashboardComponent },
];

export const STUDENT_LIVE_CLASSES_ROUTES = routes;
