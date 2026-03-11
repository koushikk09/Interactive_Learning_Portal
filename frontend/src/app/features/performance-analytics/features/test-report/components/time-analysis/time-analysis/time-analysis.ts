import { Component, computed } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart'
import { SubjectPerformance } from '../../../../../models/ui/subject-performance.model'
import feather from 'feather-icons'
import { AfterViewInit } from '@angular/core'



@Component({
  selector: 'app-time-analysis',
  standalone: true,
  imports: [
    CommonModule,
    AnalyticsChartCard,
    BarChart
  ],
  templateUrl: './time-analysis.html'
})

export class TimeAnalysis implements AfterViewInit {

  constructor(public store: AnalyticsSignalStore) { }
  ngAfterViewInit() {
    feather.replace()
  }

  /* LABELS */

  labels = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => s.subject)
  )

  /* DATA */

  values = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => s.timeTaken ?? 0)
  )

  /* DATASET */

  datasets = computed(() => [
    {
      label: 'Time (minutes)',
      data: this.values(),
      backgroundColor: [
        '#6366f1',
        '#22c55e',
        '#f59e0b',
        '#ef4444'
      ]
    }
  ])

}