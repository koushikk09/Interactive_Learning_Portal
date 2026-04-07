import { Component, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MetricCardComponent } from '../../../../shared/components/metric-card/metric-card';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';



@Component({
  selector: 'app-score-summary',
  standalone: true,
  imports: [CommonModule, MetricCardComponent],
  templateUrl: './score-summary.html'
})
export class ScoreSummaryComponent {
  constructor(public store: AnalyticsSignalStore) { }
  summary = computed(() => {
    return this.store.scoreSummaryData()
  })
}