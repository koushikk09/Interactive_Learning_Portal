import { Component, computed } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'
import { DonutChart } from '../../../../../shared/charts/donut-chart/donut-chart'
@Component({
  selector: 'app-overall-difficulty-analysis',
  standalone: true,
  imports: [CommonModule, AnalyticsChartCard, DonutChart],
  templateUrl: './overall-difficulty-analysis.html'
})
export class OverallDifficultyAnalysisComponent {

  constructor(public store: AnalyticsSignalStore) {}

  labels = computed(() => this.store.overallDifficultyLabels())

  // ✅ ADD THIS (MISSING BEFORE)
  values = computed(() => this.store.overallDifficultyValues())

}