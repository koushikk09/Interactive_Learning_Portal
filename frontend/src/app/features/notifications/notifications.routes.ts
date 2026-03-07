import { Routes } from '@angular/router';
import { NotificationsDashboard } from './pages/notifications-dashboard/notifications-dashboard';
import { DummyNotificationComponent } from './dummy/dummynotification/dummynotification';

export const NotificationsRoutes: Routes = [
  {
    path: '',
    component: NotificationsDashboard
  },
  {
  path: 'dummy/:role/:page',
  component: DummyNotificationComponent
}
];