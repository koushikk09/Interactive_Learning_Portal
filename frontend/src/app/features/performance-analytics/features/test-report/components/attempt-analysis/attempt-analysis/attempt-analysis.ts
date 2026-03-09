import { Component, computed } from '@angular/core';
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store';
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart';
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';

@Component({
  selector: 'app-attempt-analysis',
  standalone: true,
  imports: [BarChart, AnalyticsChartCard],
  templateUrl: './attempt-analysis.html'
})
export class AttemptAnalysis {

  constructor(public store: AnalyticsSignalStore) {}

  labels = ['Correct','Wrong','Unattempted'];

  datasets = computed(() => {

    const data = this.store.attemptAnalysis();

    if (!data) return [];

    return [
      {
        label: 'Questions',
        data: [
          data.correct,
          data.wrong,
          data.unattempted
        ],
        backgroundColor: [
          '#22c55e',
          '#ef4444',
          '#94a3b8'
        ],
        borderRadius: 6,
        barPercentage: 0.6,
        categoryPercentage: 0.6
      }
    ];

  });

}