import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SessionService } from './services/session.service';

export const liveClassesGuard: CanActivateFn = (route) => {
  const session = inject(SessionService);
  const router  = inject(Router);
  const user    = session.getSession();

  if (!user) return router.createUrlTree(['/login']);

  // Optional role restriction — only enforced when route.data.roles is set
  const expectedRoles = (route.data?.['roles'] as Array<'teacher' | 'student'> | undefined) ?? [];
  const userRole = (user.role as string).toLowerCase() as 'teacher' | 'student';

  if (expectedRoles.length > 0 && !expectedRoles.includes(userRole)) {
    return router.createUrlTree([
      userRole === 'teacher' ? '/instructor/live-sessions' : '/student/live-sessions',
    ]);
  }

  return true;
};