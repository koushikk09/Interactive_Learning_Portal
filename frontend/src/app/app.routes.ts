import { Routes } from '@angular/router';

export const routes: Routes = [
{
    path: 'doubts',
    loadChildren: () =>
      import('./features/doubt-clarification/doubt.routes')
        .then(m => m.DOUBT_ROUTES)
  }

];
