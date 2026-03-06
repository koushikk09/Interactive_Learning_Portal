import { CanActivateFn } from '@angular/router';
import { inject } from '@angular/core';
import { Router } from '@angular/router';

export const roleGuard: CanActivateFn = (route) => {

  const router = inject(Router);

  const expectedRole = route.data['role'];
  const userRole = localStorage.getItem('role');

  if (userRole === expectedRole) {
    return true;
  }

  router.navigate(['/login']);
  return false;
};