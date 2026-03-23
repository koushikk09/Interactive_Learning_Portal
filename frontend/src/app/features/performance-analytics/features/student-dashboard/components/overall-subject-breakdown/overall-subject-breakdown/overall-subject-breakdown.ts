import { Component, computed } from '@angular/core'
import { CommonModule } from '@angular/common'
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart'
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'




@Component({
  selector: 'app-overall-subject-breakdown',
  standalone: true,
  imports: [CommonModule, BarChart, AnalyticsChartCard],
  templateUrl: './overall-subject-breakdown.html'
})
export class OverallSubjectBreakdownComponent {

  constructor(public store: AnalyticsSignalStore) {}

  labels = computed(() =>
    this.store.overallSubjects().map(s => s.subject)
  )

  datasets = computed(() => {

    const subjects = this.store.overallSubjects()

    if (!subjects.length) return []

    return [

      {
        label: 'Correct',
        data: subjects.map(s => s.avgCorrect),
        backgroundColor: '#22c55e',
        borderRadius: 6
      },

      {
        label: 'Wrong',
        data: subjects.map(s => s.avgWrong),
        backgroundColor: '#ef4444',
        borderRadius: 6
      },

      {
        label: 'Unattempted',
        data: subjects.map(s => s.avgUnattempted),
        backgroundColor: '#94a3b8',
        borderRadius: 6
      }

    ]

  })

}