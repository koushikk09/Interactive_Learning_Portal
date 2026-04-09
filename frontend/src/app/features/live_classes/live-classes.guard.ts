import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SessionService } from './services/session.service';

export const liveClassesGuard: CanActivateFn = (route, state) => {
  const session = inject(SessionService);
  const router = inject(Router);
  const user = session.getSession();
  const expectedRoles = (route.data?.['roles'] as Array<'teacher' | 'student'> | undefined) ?? [];

  if (!user) {
    return router.createUrlTree(['/']);
  }

  const userRole = (user.role ?? '').toLowerCase() as 'teacher' | 'student';
  if (expectedRoles.length > 0 && !expectedRoles.includes(userRole)) {
    return router.createUrlTree([
      userRole === 'teacher' ? '/instructor/live-sessions' : '/student/live-sessions',
    ]);
  }

  return true;
};
