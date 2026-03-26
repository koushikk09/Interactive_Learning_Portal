import { CanActivateFn } from '@angular/router';
import { inject } from '@angular/core';
import { Router } from '@angular/router';

export const roleGuard: CanActivateFn = (route) => {

  const router = inject(Router);

  const token=sessionStorage.getItem('token');
  const expectedRole = route.data?.['role'];
  const userRole = sessionStorage.getItem('role');

  if(!token){
    router.navigate(['/login']);
    return false;
  }

  if (userRole === expectedRole) {
    return true;
  }

  router.navigate(['/login']);
  return false;
};