import { Component, computed } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store';
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart';
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';

@Component({
  selector: 'app-accuracy-analysis',
  standalone: true,
  imports: [
    CommonModule,
    AnalyticsChartCard,
    BarChart
  ],
  templateUrl: './accuracy-analysis.html'
})
export class AccuracyAnalysis {

  constructor(public store: AnalyticsSignalStore) {}

  subjects = computed(() => this.store.subjects())

  labels = computed(() =>
    this.store.subjects().map(s => s.subject)
  )

  accuracyData = computed(() =>
    this.store.subjects().map(s =>
      Math.round(
        (s.correct /
        (s.correct + s.wrong + s.unattempted)) * 100
      )
    )
  )

  correctData = computed(() =>
    this.store.subjects().map(s => s.correct)
  )

  wrongData = computed(() =>
    this.store.subjects().map(s => s.wrong)
  )

  unattemptedData = computed(() =>
    this.store.subjects().map(s => s.unattempted)
  )

}