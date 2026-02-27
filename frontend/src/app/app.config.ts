<<<<<<< Updated upstream
import { ApplicationConfig, importProvidersFrom } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideBrowserGlobalErrorListeners } from '@angular/core';
import { FormsModule } from '@angular/forms';
=======
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideAnimations } from '@angular/platform-browser/animations';
import { provideHttpClient } from '@angular/common/http';
>>>>>>> Stashed changes

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
<<<<<<< Updated upstream
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(),
    importProvidersFrom(FormsModule)
=======
    provideRouter(routes),
    provideAnimations(),
    provideHttpClient()
>>>>>>> Stashed changes
  ]
};