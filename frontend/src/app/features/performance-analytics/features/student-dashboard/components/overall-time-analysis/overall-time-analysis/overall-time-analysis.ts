import { Component, computed } from '@angular/core';
import { OverallTimeAnalysis } from '../../../../../assets/mock-data/overall-analytics.mock';
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart'
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'
import { CommonModule } from '@angular/common'


@Component({
  selector: 'app-overall-time-analysis',
  standalone: true,
  imports: [CommonModule, BarChart, AnalyticsChartCard],
  templateUrl: './overall-time-analysis.html'
})
export class OverallTimeAnalysisComponent {

  constructor(public store: AnalyticsSignalStore) { }

  labels = computed(() =>
    this.store.overallSubjectTime().map((s: OverallTimeAnalysis['subjectTime'][0]) => s.subject)
  )
  dataset = computed(() => {

    const data = this.store.overallSubjectTime()

    if (!data.length) return []

    return [
      {
        label: 'Time (min)',
        data: data.map(s => s.avgTime),

        // 🔥 Different color per subject
        backgroundColor: [
          '#6366f1', // Physics (Indigo)
          '#10b981', // Chemistry (Green)
          '#f59e0b'  // Mathematics (Orange)
        ],

        borderRadius: 6,
        barPercentage: 0.5,
        categoryPercentage: 0.5
      }
    ]

  })

}