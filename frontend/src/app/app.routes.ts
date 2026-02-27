import { Routes } from '@angular/router';

export const routes: Routes = [
     {
    path: 'test-generator',
    loadChildren: () =>
      import('./features/test-generator/test-generator.routes')
        .then(m => m.TEST_GENERATOR_ROUTES)
    },
    
 
];
