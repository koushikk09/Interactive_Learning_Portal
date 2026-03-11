import { Component, computed } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store';
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart';
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';


import { SubjectPerformance } from '../../../../../models/ui/subject-performance.model';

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

  constructor(public store: AnalyticsSignalStore) { }

  /* SUBJECT ACCURACY */

  subjectLabels = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => s.subject)
  )

  subjectAccuracy = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) =>
      Math.round(
        (s.correct / (s.correct + s.wrong + s.unattempted)) * 100
      )
    )
  )


  /* DIFFICULTY ACCURACY */

  difficultyLabels = ['Easy', 'Medium', 'Hard']

  difficultyAccuracy = computed(() => {

    const diff = this.store.difficulty()

    if (!diff) return [0, 0, 0]

    const total = diff.easy + diff.medium + diff.hard

    return [

      Math.round((diff.easy / total) * 100),

      Math.round((diff.medium / total) * 100),

      Math.round((diff.hard / total) * 100)

    ]

  })

}