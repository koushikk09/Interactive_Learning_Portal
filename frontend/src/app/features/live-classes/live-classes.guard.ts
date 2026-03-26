/**
 * Author: Renikunta Shivani
 * Description: Controls access to live class routes and prepares the live session details before navigation.
 */
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService as LiveSessionAuth } from './services/auth.service';
import { AuthService as AppAuth } from '../authentication/auth.service';
import { LiveClassAccessService } from './services/live-class-access.service';

type LiveRole = 'teacher' | 'student';

/**
 * Purpose: Normalizes a stored role value into the role names used by the live classes feature.
 * Inputs: value - Role text read from token data or local storage.
 * Output: Returns a supported live class role or null when the value is missing/unknown.
 */
const normalizeRole = (value?: string | null): LiveRole | null => {
  if (!value) return null;
  const upper = value.toUpperCase();
  if (upper === 'TEACHER' || upper === 'INSTRUCTOR') return 'teacher';
  if (upper === 'STUDENT') return 'student';
  return null;
};

/**
 * Purpose: Resolves the current app user's role for live class access checks.
 * Inputs: appAuth - Main authentication service used to read token/session data.
 * Output: Returns the normalized live class role or null when no valid role is available.
 */
const resolveRole = (appAuth: AppAuth): LiveRole | null => {
  const tokenRole = appAuth.getUserRole();
  const storedRole = sessionStorage.getItem('role');
  // Prefer the token role first and fall back to the stored role if needed.
  return normalizeRole(tokenRole ?? storedRole);
};

/**
 * Purpose: Reads the logged-in user's id and makes sure it is a valid positive number.
 * Inputs: appAuth - Main authentication service used to read the current user id.
 * Output: Returns the user id when valid, otherwise null.
 */
const resolveUserId = (appAuth: AppAuth): number | null => {
  const id = appAuth.getUserId();
  return Number.isFinite(id as number) && (id as number) > 0 ? (id as number) : null;
};

/**
 * Purpose: Makes sure the live class session storage contains the correct role and user details.
 * Inputs: role - Expected live class role, appAuth - Main authentication service, liveAuth - Live session storage service.
 * Output: Returns true when the session is ready, otherwise false.
 */
const ensureLiveSession = (role: LiveRole, appAuth: AppAuth, liveAuth: LiveSessionAuth): boolean => {
  const userId = resolveUserId(appAuth);
  // Stop early when the logged-in user id is missing because the live room depends on it.
  if (!userId) {
    return false;
  }

  const existing = liveAuth.getSession();
  if (existing && existing.role === role && existing.userId === userId) return true;

  liveAuth.setSession({
    role,
    userId,
    userName: existing?.userName?.trim() || '',
  });
  return true;
};

/**
 * Purpose: Redirects the generic live classes entry route to the correct teacher or student dashboard.
 * Inputs: None.
 * Output: Returns a route tree for navigation or the login page when the session is invalid.
 */
export const liveClassesRedirectGuard: CanActivateFn = () => {
  const router = inject(Router);
  const appAuth = inject(AppAuth);
  const liveAuth = inject(LiveSessionAuth);

  const role = resolveRole(appAuth);
  const token = sessionStorage.getItem('token');
  if (!role || !token) {
    return router.createUrlTree(['/login']);
  }

  if (!ensureLiveSession(role, appAuth, liveAuth)) {
    return router.createUrlTree(['/login']);
  }
  return router.createUrlTree([role === 'teacher' ? '/live/teacher' : '/live/student']);
};

/**
 * Purpose: Protects live class routes and refreshes student access before opening a classroom page.
 * Inputs: route - The route being activated.
 * Output: Returns true, an observable result, or a redirect route tree when access is denied.
 */
export const liveClassesSessionGuard: CanActivateFn = (route) => {
  const router = inject(Router);
  const appAuth = inject(AppAuth);
  const liveAuth = inject(LiveSessionAuth);
  const liveAccess = inject(LiveClassAccessService);

  const role = resolveRole(appAuth);
  const token = sessionStorage.getItem('token');
  const skipAccess = route.queryParamMap?.get('skipAccess') === '1';
  if (!role || !token) {
    return router.createUrlTree(['/login']);
  }

  const expected = route.data?.['expectedRole'] as LiveRole | undefined;
  // Keep users on the dashboard that matches their role when they try to open the wrong screen.
  if (expected && role !== expected) {
    return router.createUrlTree([role === 'teacher' ? '/live/teacher' : '/live/student']);
  }

  if (role === 'student' && expected === 'student') {
    if (skipAccess) {
      if (!ensureLiveSession(role, appAuth, liveAuth)) {
        return router.createUrlTree(['/login']);
      }
      return true;
    }
    const studentId = resolveUserId(appAuth);
    if (!studentId) {
      return router.createUrlTree(['/login']);
    }
    return liveAccess.refreshAccess(studentId).pipe(
      map((allowed) => {
        if (!allowed) {
          return router.createUrlTree(['/student/dashboard']);
        }
        if (!ensureLiveSession(role, appAuth, liveAuth)) {
          return router.createUrlTree(['/login']);
        }
        return true;
      })
    );
  }

  if (!ensureLiveSession(role, appAuth, liveAuth)) {
    return router.createUrlTree(['/login']);
  }
  return true;
};
