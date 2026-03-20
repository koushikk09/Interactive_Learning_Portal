import { Component } from '@angular/core'
import { CommonModule } from '@angular/common'
import { Router } from '@angular/router'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'

@Component({
  selector: 'app-test-tracking',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './test-tracking.html'
})
export class TestTrackingComponent {

  constructor(public store: AnalyticsSignalStore, private router: Router) { }

  goToReport(testId: number) {
    this.router.navigate(['/performance-analytics/test-report'], {
      queryParams: { testId }
    })
  }

}