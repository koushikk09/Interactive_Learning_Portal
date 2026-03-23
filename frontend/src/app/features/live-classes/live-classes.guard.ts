import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService as LiveSessionAuth } from './services/auth.service';
import { AuthService as AppAuth } from '../authentication/auth.service';
import { LiveClassAccessService } from './services/live-class-access.service';

type LiveRole = 'teacher' | 'student';

const normalizeRole = (value?: string | null): LiveRole | null => {
  if (!value) return null;
  const upper = value.toUpperCase();
  if (upper === 'TEACHER' || upper === 'INSTRUCTOR') return 'teacher';
  if (upper === 'STUDENT') return 'student';
  return null;
};

const resolveRole = (appAuth: AppAuth): LiveRole | null => {
  const tokenRole = appAuth.getUserRole();
  const storedRole = localStorage.getItem('role');
  return normalizeRole(tokenRole ?? storedRole);
};

const resolveUserId = (appAuth: AppAuth): number | null => {
  const id = appAuth.getUserId();
  return Number.isFinite(id as number) && (id as number) > 0 ? (id as number) : null;
};

const ensureLiveSession = (role: LiveRole, appAuth: AppAuth, liveAuth: LiveSessionAuth): boolean => {
  const userId = resolveUserId(appAuth);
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

export const liveClassesRedirectGuard: CanActivateFn = () => {
  const router = inject(Router);
  const appAuth = inject(AppAuth);
  const liveAuth = inject(LiveSessionAuth);

  const role = resolveRole(appAuth);
  const token = localStorage.getItem('token');
  if (!role || !token) {
    return router.createUrlTree(['/login']);
  }

  if (!ensureLiveSession(role, appAuth, liveAuth)) {
    return router.createUrlTree(['/login']);
  }
  return router.createUrlTree([role === 'teacher' ? '/live/teacher' : '/live/student']);
};

export const liveClassesSessionGuard: CanActivateFn = (route) => {
  const router = inject(Router);
  const appAuth = inject(AppAuth);
  const liveAuth = inject(LiveSessionAuth);
  const liveAccess = inject(LiveClassAccessService);

  const role = resolveRole(appAuth);
  const token = localStorage.getItem('token');
  const skipAccess = route.queryParamMap?.get('skipAccess') === '1';
  if (!role || !token) {
    return router.createUrlTree(['/login']);
  }

  const expected = route.data?.['expectedRole'] as LiveRole | undefined;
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
