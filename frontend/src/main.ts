import { bootstrapApplication } from '@angular/platform-browser';
import { AppComponent } from './app/app.component';
import { appConfig } from './app/app.config';
import { provideCharts, withDefaultRegisterables } from 'ng2-charts'

bootstrapApplication(AppComponent,appConfig).catch(err => console.error(err));{
  providers: [
    provideCharts(withDefaultRegisterables())
  ]
}
