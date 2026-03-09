import { CanActivateFn } from '@angular/router';

export const questionPasswordGuard: CanActivateFn = () => {

  const password = prompt('Enter Teacher Password');

  if (password === 'teacher123') {
    return true;
  }

  alert('Incorrect password');
  return false;
};