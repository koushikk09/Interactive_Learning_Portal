/**
 * Author: Srujana
 *
 * Purpose: Notifications Module Routing Configuration
 * Description:
 * - Defines routes for notifications feature
 * - Maps dashboard and dynamic dummy pages
 * - Supports role-based and page-based navigation
 */

import { Routes } from '@angular/router';
import { NotificationsDashboard } from './pages/notifications-dashboard/notifications-dashboard';
import { DummyNotificationComponent } from './dummy/dummynotification/dummynotification';

/**
 * Purpose: Route definitions for notifications module
 */
export const NotificationsRoutes: Routes = [

  /**
   * Purpose: Default route
   * - Loads Notifications Dashboard
   * Path: /notifications
   */
  {
    path: '',
    component: NotificationsDashboard
  },

  /**
   * Purpose: Dynamic route for dummy notification pages
   * Path Params:
   * - role → user role (student, parent, teacher, admin)
   * - page → specific notification page
   *
   * Example:
   * /notifications/dummy/student/live-class
   */
  {
    path: 'dummy/:role/:page',
    component: DummyNotificationComponent
  }

];