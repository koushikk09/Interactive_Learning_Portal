import { Routes } from '@angular/router';

export const routes: Routes = [
<<<<<<< HEAD
{
    path: 'doubts',
    loadChildren: () =>
      import('./features/doubt-clarification/doubt.routes')
        .then(m => m.DOUBT_ROUTES)
  }

=======
    /* {
    path: 'test-generator',
    loadChildren: () =>
      import('./features/test-generator/test-generator.routes')
        .then(m => m.TEST_GENERATOR_ROUTES)
    },*/
>>>>>>> 2e501df188bbc87cba6dbaebc80eba92635801dc
];
