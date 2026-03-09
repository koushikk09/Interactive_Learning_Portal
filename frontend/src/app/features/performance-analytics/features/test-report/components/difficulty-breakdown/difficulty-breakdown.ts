import { Component, computed } from '@angular/core';
import { DonutChart } from '../../../../shared/charts/donut-chart/donut-chart';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-difficulty-breakdown',
  standalone: true,
  imports: [DonutChart, AnalyticsChartCard, CommonModule],
  templateUrl: './difficulty-breakdown.html'
})
export class DifficultyBreakdown {

  constructor(public store: AnalyticsSignalStore) { }

  labels = ['Easy', 'Medium', 'Hard'];

  values = computed(() => {

    const diff = this.store.difficulty();

    if (!diff) return [0, 0, 0];

    return [
      diff.easy,
      diff.medium,
      diff.hard
    ];

  });

}