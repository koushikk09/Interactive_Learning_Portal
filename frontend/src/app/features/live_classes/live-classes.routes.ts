import { Routes } from '@angular/router';
import { liveClassesGuard } from './live-classes.guard';
import { StudentDashboardComponent } from './pages/student-dashboard/student-dashboard.component';
import { TeacherDashboardComponent } from './pages/teacher-dashboard/teacher-dashboard.component';
import { ScheduleLiveClassComponent } from './components/schedule-live-class/schedule-live-class.component';
import { LiveRoomComponent } from './components/live-room/live-room.component';
import { RoleSelectComponent } from './pages/live-classes-redirect/role-select.component';

export const routes: Routes = [
  { path: '', redirectTo: 'student', pathMatch: 'full' },
  { path: 'role-select', component: RoleSelectComponent },
  {
    path: 'teacher',
    component: TeacherDashboardComponent,
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
  },
  {
    path: 'instructor',
    component: TeacherDashboardComponent,
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
  },
  {
    path: 'teacher/schedule',
    component: ScheduleLiveClassComponent,
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
  },
  {
    path: 'instructor/schedule',
    component: ScheduleLiveClassComponent,
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
  },
  {
    path: 'teacher/schedule/:id',
    component: ScheduleLiveClassComponent,
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
  },
  {
    path: 'instructor/schedule/:id',
    component: ScheduleLiveClassComponent,
    canActivate: [liveClassesGuard],
    data: { roles: ['teacher'] },
  },
  {
    path: 'student',
    component: StudentDashboardComponent,
    canActivate: [liveClassesGuard],
    data: { roles: ['student'] },
  },
  {
    path: 'live/:id/:role',
    component: LiveRoomComponent,
    canActivate: [liveClassesGuard],
  },
  { path: '**', redirectTo: '' },
];

export const LIVE_CLASSES_ROUTES = routes;
