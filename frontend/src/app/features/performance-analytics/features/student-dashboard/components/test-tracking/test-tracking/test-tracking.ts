import { Component, signal, computed } from '@angular/core'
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

  filterStatus = signal<'ALL' | 'ATTEMPTED' | 'MISSED'>('ALL');

  filteredTests = computed(() => {
    const status = this.filterStatus();
    const tests = this.store.testTracking();
    if (status === 'ALL') return tests;
    return tests.filter(t => t.status === status);
  });

  constructor(public store: AnalyticsSignalStore, private router: Router) { }

  setFilter(status: 'ALL' | 'ATTEMPTED' | 'MISSED') {
    this.filterStatus.set(status);
  }

  goToReport(testId: number) {
    this.router.navigate(['/performance-analytics/test-report'], {
      queryParams: { testId }
    })
  }

}