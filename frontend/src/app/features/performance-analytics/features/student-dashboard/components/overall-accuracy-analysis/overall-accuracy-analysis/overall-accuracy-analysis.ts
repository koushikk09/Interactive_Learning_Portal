import { Component, computed } from '@angular/core'
import { CommonModule } from '@angular/common'
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart'
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'




@Component({
  selector: 'app-overall-accuracy-analysis',
  standalone: true,
  imports: [CommonModule, BarChart, AnalyticsChartCard],
  templateUrl: './overall-accuracy-analysis.html'
})
export class OverallAccuracyAnalysisComponent {

  constructor(public store: AnalyticsSignalStore) { }

  subjectLabels = computed(() =>
    this.store.overallSubjectAccuracy().map(s => s.subject)
  )

  subjectDataset = computed(() => [
    {
      label: 'Accuracy %',
      data: this.store.overallSubjectAccuracy().map(s => s.accuracy),
      backgroundColor: '#6366f1'
    }
  ])

  difficultyLabels = computed(() =>
    this.store.overallDifficultyAccuracy().map(d => d.level)
  )

  difficultyDataset = computed(() => [
    {
      label: 'Accuracy %',
      data: this.store.overallDifficultyAccuracy().map(d => d.accuracy),
      backgroundColor: '#22c55e'
    }
  ])

}